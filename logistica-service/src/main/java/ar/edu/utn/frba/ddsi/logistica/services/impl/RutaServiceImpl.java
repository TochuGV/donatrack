package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.common.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.common.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.logistica.config.WareHouseConfig;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.CambioEstadoEntregaRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI.PollingResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI.RoutingResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.ruta.CambioEstadoRutaRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.ruta.RequestIdRutaResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.ruta.MetricasRutasResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.ruta.RutaResponse;
import ar.edu.utn.frba.ddsi.logistica.events.LogisticaEventPublisher;
import ar.edu.utn.frba.ddsi.logistica.events.UbicacionMockPublisher;
import ar.edu.utn.frba.ddsi.logistica.mappers.RequestIdRutaMapper;
import ar.edu.utn.frba.ddsi.logistica.mappers.RutaMapper;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.viaje.Viaje;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.EstadoRuta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.generadorRutas.EstadoRequestIdRuta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.generadorRutas.GeneradorRutas;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Parada;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.generadorRutas.RequestIdRuta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Ubicacion;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.CamionRepository;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.RequestIdRutaRepository;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.ViajeRepository;
import ar.edu.utn.frba.ddsi.logistica.services.EntregaService;
import ar.edu.utn.frba.ddsi.logistica.services.RutaService;
import io.micrometer.core.instrument.MeterRegistry;

import java.util.Optional;
import java.time.LocalDateTime;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
  private final RequestIdRutaMapper requestIdMapper;
  private final LogisticaEventPublisher publisher;
  private final UbicacionMockPublisher ubicacionMockPublisher;
  private final ViajeRepository viajeRepository;
  private final WareHouseConfig wareHouseConfig;
  private final RequestIdRutaRepository requestIdRutaRepository;
  private final MeterRegistry meterRegistry;

  @Override
  public Page<RutaResponse> getAll(Pageable pageable) {
    return this.repository.findAll(pageable).map(this.mapper::toResponse);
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
  public MetricasRutasResponse obtenerMetricas() {
    long total = this.repository.count();
    long enProceso = this.repository.countByEstadoActual(EstadoRuta.EN_PROCESO);
    long finalizadas = this.repository.countByEstadoActual(EstadoRuta.FINALIZADA);
    long pendientes = this.requestIdRutaRepository.countPendientes();
    return new MetricasRutasResponse(total, enProceso, finalizadas, pendientes);
  }

  @Override
  @Transactional
  //Escribis en base de datos y haces una request a un service externo.
  public void generarRutas() {
    this.limpiarRequestsPendientes();
    this.limpiarEntregasNoRecibidas();

    List<Camion> camionesDisponibles = this.camionRepository.findRandomAvailable(10);

    List<EntregaDTO> entregasPendientes = entregaService.obtenerEntregasPendientes();
    List<EntregaDTO> entregasDelDia = entregaService.obtenerEntregasDelDia();

    List<EntregaDTO> entregas = new ArrayList<>(entregasPendientes);
    entregas.addAll(entregasDelDia);

    if (entregas.isEmpty()) {
      log.warn("Generación de rutas omitida | motivo=sin_entregas");
      return;
    }

    if (camionesDisponibles.isEmpty()) {
      log.warn("Generación de rutas omitida | motivo=sin_camiones_disponibles entregasPendientes={}", entregas.size());
      return;
    }

    int loteSize = 100;
    int cantidadLote = (int) Math.ceil((double) entregas.size() / loteSize);

    for (int i = 0; i < cantidadLote; i++) {
      int inicio = i * loteSize;
      int fin = Math.min(inicio + loteSize, entregas.size());
      List<EntregaDTO> loteEntrega = entregas.subList(inicio, fin);

      log.info("Enviando lote a generador de rutas | lote={}/{} entregas={} camiones={}",
          i + 1, cantidadLote, loteEntrega.size(), camionesDisponibles.size());
      try {
        String requestId = this.generadorRutas.generarRutas(loteEntrega, camionesDisponibles);
        requestIdRutaRepository.save(new RequestIdRuta(requestId));
        log.info("Solicitud de ruta persistida | requestId={}", requestId);
      } catch (Exception e) {
        log.warn("Error interactuando con generador de rutas | lote={}/{} mensaje={}",
            i + 1, cantidadLote, e.getMessage());
      }
    }
  }

  @Override
  @Async("generadorRutasExecutor")
  @Transactional
  public void procesarRutasGeneradas(RoutingResponse payload) {
    try {
      if (payload.data() != null && payload.data().routes() != null) {
        Optional<RequestIdRuta> requestOpt = this.requestIdRutaRepository.findById(payload.request_id());
        if (requestOpt.isEmpty()) {
          log.warn("Webhook de rutas ignorado | requestId={} motivo=request_no_encontrada", payload.request_id());
          return;
        }

        RequestIdRuta requestIdRuta = requestOpt.get();
        if (!requestIdRuta.isPendiente()) {
          log.warn("Webhook de rutas ignorado | requestId={} motivo=ya_procesada estado={}",
              payload.request_id(), requestIdRuta.estadoActual().getEstadoRequestIdRuta());
          return;
        }

        this.guardarRuta(requestIdRuta, payload.data());
        log.info("Rutas guardadas correctamente desde webhook | requestId={}", payload.request_id());
      }
    } catch (Exception e) {
      log.error("Error guardando rutas asíncronamente | requestId={} mensaje={}",
          payload.request_id(), e.getMessage(), e);
      //throw e; hacer throw para metodos async no hace falta, ya que al que hace la peticion nunca le va a llegar al ser asincronica
    }
  }

  @Override
  public List<RequestIdRutaResponse> realizarPolling() {
    List<RequestIdRuta> idsPendientes = this.requestIdRutaRepository.findAllPendientesList();

    if (idsPendientes.isEmpty()) {
      log.debug("Polling de rutas omitido | pendientes=0");
      return null;
    }
    log.info("Iniciando polling de fallback de rutas | pendientes={}", idsPendientes.size());

    for (RequestIdRuta requestActual : idsPendientes) {
      String requestId = requestActual.getId();
      try {
        //aca el try catch con logger se deja ya que al ser multiples requests, si una falla, no tengo forma de volver al estado
        //anterior, por lo que no puedo tirar una excepcion, asi que se logea cual fallo
        procesarRequestId(requestActual);
      } catch (Exception e) {
        log.error("Error durante polling de ruta | requestId={} mensaje={}", requestId, e.getMessage(), e);
      }
    }

    return idsPendientes.stream().map(requestIdMapper::toResponse).toList();
  }

  @Override
  @Transactional //Multiples Escrituras a Base de Datos
  public RequestIdRutaResponse realizarPollingById(String requestId) {
    RequestIdRuta requestIdPendiente = this.requestIdRutaRepository.findById(requestId).
      orElseThrow(() -> new ResourceNotFoundException("No se encontro la request: " + requestId));
    if(!requestIdPendiente.estadoActual().getEstadoRequestIdRuta().equals(EstadoRequestIdRuta.PENDIENTE))
      throw new BusinessException("No puede Realizarce Polling de una request fallida o ya realizada.");
    log.info("Iniciando polling manual de ruta | requestId={}", requestId);
    //El try catch ya se hace desde mas adentro, si yo pongo otro try catch aca que no tire una excepcion
    //entonces el error nunca pasa al handler
    procesarRequestId(requestIdPendiente);
    return this.requestIdMapper.toResponse(requestIdPendiente);
  }

  private void procesarRequestId(RequestIdRuta requestActual) {
    String requestId = requestActual.getId();
    PollingResponse response = this.generadorRutas.consultarEstadoPlanificacion(requestId);
    if (response != null && "COMPLETED".equals(response.status()) && response.result() != null) {
      log.info("Rutas recuperadas mediante polling | requestId={}", requestId);
      this.guardarRuta(requestActual, response.result());
    }
  }
  
  @Override
  @Transactional
  //Cambia el estado de la Ruta, actualiza los estados de múltiples Entregas, publica eventos, y guarda/modifica objetos Viaje y Camion
  public RutaResponse cambiarEstadoRuta(String id, CambioEstadoRutaRequest request) {
    Ruta ruta = this.findById(id);
    EstadoRuta nuevoEstado = EstadoRuta.valueOf(request.nuevoEstado());

    ruta.cambiarEstado(nuevoEstado);
    this.actualizarEstadoEntregasRuta(ruta, nuevoEstado);

    if (nuevoEstado == EstadoRuta.EN_PROCESO)
      this.gestionarInicioRuta(ruta);
    else if (nuevoEstado == EstadoRuta.FINALIZADA)
      this.gestionarFinRuta(ruta);

    Ruta guardada = this.repository.save(ruta);
    this.meterRegistry.counter("donatrack.rutas.estado", "estado", nuevoEstado.name()).increment();
    log.info("Estado de ruta actualizado | rutaId={} nuevoEstado={}", id, nuevoEstado);
    return this.mapper.toResponse(guardada);
  }

  private void gestionarInicioRuta(Ruta ruta) {
    Viaje nuevoViaje = new Viaje(ruta, new Ubicacion(wareHouseConfig.getLatitud(), wareHouseConfig.getLongitud()));
    Viaje viajeGuardado = this.viajeRepository.save(nuevoViaje);
    this.ubicacionMockPublisher.iniciar(
        viajeGuardado.obtenerCamion().getPatente(),
        viajeGuardado.getUbicacionActual(),
        viajeGuardado.getUbicacionesParadas());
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
      this.ubicacionMockPublisher.detener(viaje.obtenerCamion().getPatente());
    }
  }

  private Ruta findById(String id){
    return this.repository.findById(id)
      .orElseThrow(() -> new ResourceNotFoundException("No se encontró a ninguna ruta con el ID: " + id));
  }


  private Ruta findByCamionId(String id){
    return this.repository.findByCamionId(id)
      .orElseThrow(() -> new ResourceNotFoundException("No se encontró a ninguna ruta asociada a un camion con ID: " + id));
  }

  private void guardarRuta(RequestIdRuta requestId, RoutingResponse.Data resultadoRequest){
    if (requestId == null || !requestId.isPendiente()) {
      assert requestId != null;
      log.error("Callback o polling recibido para solicitud desconocida o ya procesada | requestId={}", requestId.getId());
      throw new IllegalArgumentException("RequestId inválido o no reconocido: " + requestId.getId());
    }
    List<Ruta> rutasGeneradas = resultadoRequest.routes().stream()
      .map(route -> {
        Camion camion = camionRepository.findById(route.truckId())
          .orElseThrow(() -> new ResourceNotFoundException("Camion no encontrado: " + route.truckId()));
        camion.asignarRuta();
        this.camionRepository.save(camion);

        List<Entrega> entregas = route.stops().stream()
          .map(stop -> entregaService.asignarEntrega(stop.deliveryCode()))
          .toList();

        return mapper.toEntity(route, camion, entregas, requestId);
      })
      .toList();

    rutasGeneradas.forEach(this.repository::save);
    requestId.cambiarEstado(EstadoRequestIdRuta.REALIZADO);
    this.requestIdRutaRepository.save(requestId);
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
  }

  private void limpiarRequestsPendientes(){
    List<RequestIdRuta> requestsVencidas = this.requestIdRutaRepository.findAllPendientesList();
    requestsVencidas.forEach(requestIdRuta -> requestIdRuta.cambiarEstado(EstadoRequestIdRuta.FALLIDO));
    this.requestIdRutaRepository.saveAll(requestsVencidas);
  }

  private void limpiarEntregasNoRecibidas() {
    LocalDateTime hace24Horas = LocalDateTime.now().minusHours(24);
    List<Ruta> rutasFinalizadasAyer = this.repository.findAllList()
      .stream()
      .filter(r -> {
        var estadoActual = r.estadoActual();
        return estadoActual.getEstadoRuta() == EstadoRuta.FINALIZADA
          && estadoActual.getFechaInicio() != null
          && !estadoActual.getFechaInicio().isBefore(hace24Horas);
      })
      .toList();

    List<Entrega> entregasAyer = rutasFinalizadasAyer.stream()
      .flatMap(ruta -> ruta.obtenerParadas().stream())
      .map(Parada::getEntregaAsociada)
      .filter(Objects::nonNull)
      .toList();
    this.entregaService.limpiarEntregasEnTraslado(entregasAyer);
  }
}
