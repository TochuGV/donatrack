package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dto.entrega.CambioEstadoEntregaRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI.RoutingResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.ruta.CambioEstadoRutaRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.ruta.RutaResponse;
import ar.edu.utn.frba.ddsi.logistica.events.LogisticaEventPublisher;
import ar.edu.utn.frba.ddsi.logistica.mappers.RutaMapper;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.EstadoRuta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.GeneradorRutas;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Parada;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.CamionRepository;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.logistica.services.EntregaService;
import ar.edu.utn.frba.ddsi.logistica.services.RutaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class RutaServiceImpl implements RutaService{
  private final RutaRepository repository;
  private final CamionRepository camionRepository;
  private final EntregaService entregaService;
  private final GeneradorRutas generadorRutas;
  private final RutaMapper mapper;
  private final LogisticaEventPublisher publisher;

  public RutaServiceImpl(RutaRepository repository, CamionRepository camionRepository, EntregaService entregaService, GeneradorRutas generadorRutas, RutaMapper mapper, LogisticaEventPublisher publisher) {
    this.repository = repository;
    this.camionRepository = camionRepository;
    this.entregaService = entregaService;
    this.generadorRutas = generadorRutas;
    this.mapper = mapper;
    this.publisher = publisher;
  }

  @Override
  public List<RutaResponse> getAll() {
    return this.repository.findAll().stream().map(this.mapper::toResponse).toList();
  }

  @Override
  public RutaResponse getById(Long id) {
    return this.mapper.toResponse(this.findById(id));
  }

  @Override
  public RutaResponse getByCamionId(Long camionId) {
    return this.mapper.toResponse(this.findByCamionId(camionId));
  }

  private Ruta findById(Long id){
    return this.repository.findById(id)
        .orElseThrow(() -> new IllegalArgumentException("No se encontró a ninguna ruta con el ID: " + id));
  }

  private Ruta findByCamionId(Long id){
    return this.repository.findByCamionId(id)
        .orElseThrow(() -> new IllegalArgumentException("No se encontró a ninguna ruta asociada a un camion con ID: " + id));
  }

  @Override
  public void generarRutas() {
    List<Camion> camionesDisponibles = this.camionRepository.findAll().
        stream().filter(Camion::isDisponible).toList();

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
        this.generadorRutas.generarRutas(loteEntrega, camionesDisponibles);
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
      List<Ruta> rutasGeneradas = payload.data().routes().stream()
              .map(route -> {
                Camion camion = camionRepository.findById(Long.parseLong(route.truckId()))
                        .orElseThrow(() -> new RuntimeException("Camion no encontrado: " + route.truckId()));

                List<Entrega> entregas = route.stops().stream()
                        .map(stop -> entregaService.asignarEntrega(Long.parseLong(stop.deliveryCode())))
                        .toList();

                return mapper.toEntity(route, camion, entregas);
              })
              .toList();

      rutasGeneradas.forEach(this.repository::save);
      log.info("Rutas generadas y guardadas exitosamente");
    } catch (Exception e) {
      log.error("Fallo guardando las rutas asíncronamente. Motivo: {}", e.getMessage(), e);
      throw e;
    }
    // TODO: Cambiar lógica de búsqueda en repositorios. Sugerencia de Bulk Fetch (Búsqueda en lote), como también nos dijeron que hagamos entre servicios pedir en cantidad y no de a uno (+ performance y - llamadas HTTP)
    // REVISAR ESTO EN TODOS LADOS DONDE SE HACE UN FIND BY ID, ESTO PUEDE SER UN PROBLEMA DE PERFORMANCE
  }

  @Override
  public RutaResponse cambiarEstadoRuta(Long id, CambioEstadoRutaRequest request) {
    Ruta ruta = this.findById(id);
    EstadoRuta nuevoEstado = EstadoRuta.valueOf(request.nuevoEstado());
    ruta.cambiarEstado(nuevoEstado);

    this.actualizarEstadoEntregasRuta(ruta, nuevoEstado);

    return this.mapper.toResponse(this.repository.save(ruta));
  }

  private void actualizarEstadoEntregasRuta(Ruta ruta, EstadoRuta nuevoEstado) {
    List<Entrega> entregas = ruta.obtenerParadas().stream().map(Parada::getEntregaAsociada).toList();

    if (nuevoEstado == EstadoRuta.EN_PROCESO){
      CambioEstadoEntregaRequest cambioEstadoEntrega = new CambioEstadoEntregaRequest(
        EstadoEntrega.EN_TRASLADO.toString(),
        "Ha iniciado la ruta."
      );
      entregas.forEach(e -> this.entregaService.cambiarEstadoEntrega(e.getId(), cambioEstadoEntrega));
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
          this.entregaService.cambiarEstadoEntrega(e.getId(), cambioEstadoEntrega);
          this.publisher.publicarNotificacionEntregaNoSatisfactoria(e, motivo);
        }
      });
    }
  }
}
