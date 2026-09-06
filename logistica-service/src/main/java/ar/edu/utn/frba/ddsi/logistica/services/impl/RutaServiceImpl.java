package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.config.WareHouseConfig;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.CambioEstadoEntregaRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI.PollingResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI.RoutingResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.ruta.CambioEstadoRutaRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.ruta.RutaResponse;
import ar.edu.utn.frba.ddsi.logistica.events.LogisticaEventPublisher;
import ar.edu.utn.frba.ddsi.logistica.mappers.RutaMapper;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.dashboard.Viaje;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.EstadoRuta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.GeneradorRutas;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Parada;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Ubicacion;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.CamionRepository;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.ViajeRepository;
import ar.edu.utn.frba.ddsi.logistica.services.EntregaService;
import ar.edu.utn.frba.ddsi.logistica.services.RutaService;

import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RutaServiceImpl implements RutaService {
  private final RutaRepository repository;
  private final CamionRepository camionRepository;
  private final EntregaService entregaService;
  private final GeneradorRutas generadorRutas;
  private final RutaMapper mapper;
  private final LogisticaEventPublisher publisher;
  private final Set<String> solicitudesPendientes = ConcurrentHashMap.newKeySet();
  private final Set<String> solicitudesRealizadas = ConcurrentHashMap.newKeySet();
  private final ViajeRepository viajeRepository;
  private final WareHouseConfig wareHouseConfig;

  @Override
  public List<RutaResponse> getAll() {
    return this.repository.findAll().stream().map(this.mapper::toResponse).toList();
  }

  @Override
  public RutaResponse getById(String id) {
    return this.mapper.toResponse(this.findById(id));
  }

  @Override
  public RutaResponse getByCamionId(String id) {
    return this.mapper.toResponse(this.findByCamionId(id));
  }

  @Override
  public void generarRutas() {
    List<Camion> camionesDisponibles = this.camionRepository.findRandomAvailable(10);

    List<EntregaDTO> entregasPendientes = entregaService.obtenerEntregasPendientes();
    List<EntregaDTO> entregasDelDia = entregaService.obtenerEntregasDelDia();

    List<EntregaDTO> entregas = new ArrayList<>(entregasPendientes);
    entregas.addAll(entregasDelDia);

    if (entregas.isEmpty()) {
      log.warn("No hay entregas para enviar al generador de rutas.");
      return;
    }

    int loteSize = 100;
    int cantidadLote = (int) Math.ceil((double) entregas.size() / loteSize);

    for (int i = 0; i < cantidadLote; i++) {
      int inicio = i * loteSize;
      int fin = Math.min(inicio + loteSize, entregas.size());
      List<EntregaDTO> loteEntrega = entregas.subList(inicio, fin);

      log.info("Enviando las entregas del dia y los camiones disponibles al componente externo...");
      try {
        String requestId = this.generadorRutas.generarRutas(loteEntrega, camionesDisponibles);
        log.info("GUARDANDO ID DE REQUEST NUEVA");
        this.solicitudesPendientes.add(requestId);
        this.solicitudesRealizadas.add(requestId);
      } catch (Exception e) {
        log.warn("Error al interactuar con el generador de rutas: {}", e.getMessage());
      }
    }
  }

  @Override
  @Async("generadorRutasExecutor")
  @Transactional
  public void procesarRutasGeneradas(RoutingResponse payload) {
    try {
      if (payload.data() != null && payload.data().routes() != null)
        this.guardarRuta(payload.request_id(), payload.data());
    } catch (Exception e) {
      log.error("Fallo guardando las rutas asíncronamente. Motivo: {}", e.getMessage(), e);
      throw e;
    }
  }

  @Override
  public void realizarPolling() {
    if (this.solicitudesPendientes.isEmpty()) {
      log.debug("No hay solicitudes pendientes");
      return;
    }
    log.info("Iniciando polling de fallback para {} solicitudes pendientes...", this.solicitudesPendientes.size());
    List<String> idsPendientes = new ArrayList<>(this.solicitudesPendientes);

    for (String requestId : idsPendientes) {
      try {
        PollingResponse response = this.generadorRutas.consultarEstadoPlanificacion(requestId);
        if (response != null && "COMPLETED".equals(response.status()) && response.result() != null) {
          log.info("¡Fallback exitoso! Recuperadas las rutas para el ID: {}", requestId);
          this.guardarRuta(requestId, response.result());
        } else if (response != null && "ERROR".equals(response.status())) {
          log.error("Error para request {}. {}", requestId, response.error());
        }
      } catch (Exception e) {
        log.error("Error durante el polling del ID {}: {}", requestId, e.getMessage());
      }
    }
  }

  @Override
  public RutaResponse cambiarEstadoRuta(String id, CambioEstadoRutaRequest request) {
    Ruta ruta = this.findById(id);
    EstadoRuta nuevoEstado = EstadoRuta.valueOf(request.nuevoEstado());

    ruta.cambiarEstado(nuevoEstado);
    this.actualizarEstadoEntregasRuta(ruta, nuevoEstado);

    if (nuevoEstado == EstadoRuta.EN_PROCESO)
      this.gestionarInicioRuta(ruta);
    else if (nuevoEstado == EstadoRuta.FINALIZADA)
      this.gestionarFinRuta(ruta);

    return this.mapper.toResponse(this.repository.save(ruta));
  }

  private void gestionarInicioRuta(Ruta ruta) {
    Viaje nuevoViaje = new Viaje(ruta, new Ubicacion(wareHouseConfig.getLatitud(), wareHouseConfig.getLongitud()));
    this.viajeRepository.save(nuevoViaje);
  }

  private void gestionarFinRuta(Ruta ruta) {
    Camion camionAsociado = ruta.getCamionAsociado();
    camionAsociado.liberar();
    this.camionRepository.save(camionAsociado);

    Optional<Viaje> viajeOptional = this.viajeRepository.findByRutaId(ruta.getId().toString());

    if (viajeOptional.isPresent()) {
      Viaje viaje = viajeOptional.get();
      viaje.finalizarViaje();
      this.viajeRepository.save(viaje);
    }
  }

  private Ruta findById(String id){
    return this.repository.findById(id)
      .orElseThrow(() -> new IllegalArgumentException("No se encontró a ninguna ruta con el ID: " + id));
  }


  private Ruta findByCamionId(String id){
    return this.repository.findByCamionId(id)
      .orElseThrow(() -> new IllegalArgumentException("No se encontró a ninguna ruta asociada a un camion con ID: " + id));
  }

  private void guardarRuta(String requestId, RoutingResponse.Data resultadoRequest){
    if (requestId == null || !this.solicitudesPendientes.contains(requestId)) {
      log.error("¡ALERTA! Se recibió un callback/polling con un RequestId desconocido o ya procesado: {}", requestId);
      throw new IllegalArgumentException("RequestId inválido o no reconocido: " + requestId);
    }
    List<Ruta> rutasGeneradas = resultadoRequest.routes().stream()
      .map(route -> {
        Camion camion = camionRepository.findById(route.truckId())
          .orElseThrow(() -> new RuntimeException("Camion no encontrado: " + route.truckId()));
        camion.asignarRuta();
        this.camionRepository.save(camion);

        List<Entrega> entregas = route.stops().stream()
          .map(stop -> entregaService.asignarEntrega(stop.deliveryCode()))
          .toList();

        return mapper.toEntity(route, camion, entregas);
      })
      .toList();

    rutasGeneradas.forEach(this.repository::save);
    this.solicitudesPendientes.remove(requestId);
  }

  private void actualizarEstadoEntregasRuta(Ruta ruta, EstadoRuta nuevoEstado) {
    List<Entrega> entregas = ruta.obtenerParadas().stream().map(Parada::getEntregaAsociada).toList();

    if (nuevoEstado == EstadoRuta.EN_PROCESO){
      CambioEstadoEntregaRequest cambioEstadoEntrega = new CambioEstadoEntregaRequest(
        EstadoEntrega.EN_TRASLADO.toString(),
        "Ha iniciado la ruta."
      );
      entregas.forEach(e -> this.entregaService.cambiarEstadoEntrega(e.getId().toHexString(), cambioEstadoEntrega));
      this.publisher.publicarNotificacionInicioRuta(ruta);
    }

    else if (nuevoEstado == EstadoRuta.FINALIZADA) {
      String motivo = "Ha finalizado la ruta y no fue entregada.";

      CambioEstadoEntregaRequest cambioEstadoEntrega = new CambioEstadoEntregaRequest(
        EstadoEntrega.NO_RECIBIDA.toString(),
        motivo
      );

      entregas.forEach(e -> {
        if (e.estadoActual().getEstadoEntrega() == EstadoEntrega.EN_TRASLADO) {
          this.entregaService.cambiarEstadoEntrega(e.getId().toHexString(), cambioEstadoEntrega);
          this.publisher.publicarNotificacionEntregaNoSatisfactoria(e, motivo);
        }
      });
    }
  }
}
