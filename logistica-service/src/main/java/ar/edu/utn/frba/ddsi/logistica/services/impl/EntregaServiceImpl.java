package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.common.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.logistica.clients.DonacionesGrpcClient;
import ar.edu.utn.frba.ddsi.logistica.clients.DonacionesRestClient;
import ar.edu.utn.frba.ddsi.logistica.dto.donacion.DonacionDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.CambioEstadoEntregaRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.DonacionEntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.logistica.events.LogisticaEventPublisher;
import ar.edu.utn.frba.ddsi.logistica.mappers.EntregaMapper;
import ar.edu.utn.frba.ddsi.logistica.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Medida;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Unidad;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Direccion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Ubicacion;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.EntregaRepository;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.RutaRepository;
import ar.edu.utn.frba.ddsi.logistica.services.EntregaService;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.*;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class EntregaServiceImpl implements EntregaService {
  private final EntregaRepository repository;
  private final DonacionesRestClient client;
  private final DonacionesGrpcClient clientGrpc;
  private final EntregaMapper mapper;
  private final LogisticaEventPublisher publisher;
  private final RutaRepository rutaRepository;
  private final MeterRegistry meterRegistry;

  @Override
  @Transactional
  /*hace múltiples operaciones de escritura (entregas.forEach(repository::save)) y, además, interactúa con un servicio externo (Donaciones)*/
  public List<EntregaDTO> obtenerEntregasDelDia() {
    List<DonacionEntregaDTO> entregasDelDia = clientGrpc.buscarEntregasDelDia();
    Map<Ubicacion, List<Donacion>> donacionesPorUbicacion = this.agruparDonacionesPorUbicacion(entregasDelDia);

    List<Entrega> entregas = new ArrayList<>();
    for (Map.Entry<Ubicacion, List<Donacion>> entry : donacionesPorUbicacion.entrySet()) {
      Ubicacion ubicacion = entry.getKey();
      List<Donacion> donaciones = entry.getValue();

      double pesoTotal = donaciones.stream().mapToDouble(d -> d.getPeso().getValor()).sum();
      double volumenTotal = donaciones.stream().mapToDouble(d -> d.getVolumen().getValor()).sum();

      DonacionEntregaDTO dtoRepresentativo = entregasDelDia.stream()
          .filter(dto -> mapper.toEntity(dto.ubicacion()).equals(ubicacion))
          .findFirst().get();
      Direccion destino = mapper.toEntity(dtoRepresentativo.direccion(), dtoRepresentativo.ubicacion());

      Entrega entrega = new Entrega(
          destino,
          new Medida(pesoTotal, Unidad.KILOGRAMOS),
          new Medida(volumenTotal, Unidad.METROS_CUBICOS)
      );
      entrega.agregarDonaciones(donaciones.toArray(new Donacion[0]));
      this.actualizarEstadoDonacionesEntrega(entrega, EstadoEntrega.PENDIENTE, "Estado inicial de la entrega.");
      entregas.add(entrega);

    }

    entregas.forEach(repository::save);
    log.info("Entregas del día agrupadas y guardadas | entregas={} donaciones={}", entregas.size(), entregasDelDia.size());
    return entregas.stream().map(mapper::toDto).toList();
  }

  @Override
  public List<EntregaDTO> obtenerEntregasPendientes() {
    List<Entrega> entregasPendientes = this.repository.findAll().stream()
        .filter(e -> e.estadoActual().getEstadoEntrega() == EstadoEntrega.PENDIENTE).toList();

    log.info("Entregas pendientes consultadas | cantidad={}", entregasPendientes.size());
    return entregasPendientes.stream().map(mapper::toDto).toList();
  }

  @Override
  public List<EntregaResponse> getAll(Long entidadId, String estado) {
    return this.repository.findAll().stream()
      .filter(entrega -> entidadId == null || this.coincideId(entrega, entidadId))
      .filter(entrega -> estado == null || entrega.estadoActual().getEstadoEntrega().name().equalsIgnoreCase(estado))
      .map(this.mapper::toResponse).toList();
  }

  @Override
  public Page<EntregaResponse> obtenerEntregasPaginadas(Long entidadId, List<String> estados, Pageable pageable) {
    List<EstadoEntrega> estadosEnum = (estados == null || estados.isEmpty())
        ? List.of()
        : estados.stream()
            .filter(Objects::nonNull)
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .map(s -> EstadoEntrega.valueOf(s.toUpperCase()))
            .toList();
    return this.repository.findEntregasByEntidadId(entidadId, estadosEnum, pageable).map(this.mapper::toResponse);
  }

  @Override
  public Page<EntregaResponse> obtenerEntregasEnTraslado(Long entidadId, Pageable pageable){
    return this.repository.findEntregasEnTrasladoByEntidadId(entidadId, pageable).map(this.mapper::toResponse);
  }

  @Override
  public  Page<DonacionDTO> obtenerDonacionesEnTraslado(Long humanoId, Long juridicaId, Pageable pageable){
    if(humanoId != null && juridicaId != null) throw new RuntimeException("Solo consultar un tipo de Donante a la Vez!");
    return this.repository.findDonacionesEnTrasladoByDonanteId(humanoId, juridicaId, pageable).map(this.mapper::toDto);
  }

  @Override
  public EntregaResponse getById(String id) {
    return this.mapper.toResponse(this.buscarPorId(id));
  }

  @Override
  @Transactional
  /*Motivo: Modifica una entrega, dispara una petición REST, publica un evento en RabbitMQ y luego guarda en la base de datos.*/
  public EntregaResponse cambiarEstadoEntrega(String id, CambioEstadoEntregaRequest request) {
    Entrega entrega = this.buscarPorId(id);
    EstadoEntrega nuevoEstado = EstadoEntrega.valueOf(request.nuevoEstado());
    entrega.cambiarEstado(nuevoEstado, request.motivo());
    this.actualizarEstadoDonacionesEntrega(entrega, nuevoEstado, request.motivo());
    Entrega guardada = this.repository.save(entrega);
    this.meterRegistry.counter("donatrack.entregas.estado", "estado", nuevoEstado.name()).increment();
    log.info("Estado de entrega actualizado | entregaId={} nuevoEstado={}", id, nuevoEstado);
    return this.mapper.toResponse(guardada);
  }

  @Override
  public void delete(String id) {
    Entrega entregaABorrar = this.buscarPorId(id);
    this.repository.delete(entregaABorrar);
  }

  @Override
  @Transactional
  //Escribe en Base de Datos
  public Entrega asignarEntrega(String id) {
    Entrega entrega = this.buscarPorId(id);
    EstadoEntrega nuevoEstado = EstadoEntrega.ASIGNADA;
    String motivo = "La entrega fue asignada a una ruta";
    entrega.cambiarEstado(nuevoEstado, motivo);
    Entrega guardada = this.repository.save(entrega);
    this.meterRegistry.counter("donatrack.entregas.estado", "estado", nuevoEstado.name()).increment();
    return guardada;
  }

  @Override
  public void limpiarEntregasEnTraslado(List<Entrega> entregas) {
    if (entregas == null || entregas.isEmpty()) return;

    String motivo = "Ha finalizado la ruta y no fue entregada.";

    entregas.stream()
        .filter(Objects::nonNull)
        .filter(entrega -> entrega.estadoActual().getEstadoEntrega() == EstadoEntrega.EN_TRASLADO)
        .forEach(entrega -> {
          entrega.cambiarEstado(EstadoEntrega.NO_RECIBIDA, motivo);
          this.actualizarEstadoDonacionesEntrega(entrega, EstadoEntrega.NO_RECIBIDA, motivo);
          this.repository.save(entrega);
          this.meterRegistry.counter("donatrack.entregas.estado", "estado", EstadoEntrega.NO_RECIBIDA.name()).increment();
        });
  }

  private boolean coincideId(Entrega entrega, Long entidadId) {
    return entrega.obtenerDonaciones().stream().anyMatch(donacion ->
      (entidadId != null && entidadId.equals(donacion.getIdEntidad()))
    );
  }

  private void actualizarEstadoDonacionesEntrega(Entrega entrega, EstadoEntrega nuevoEstado, String motivo) {
    String nuevoEstadoDonacion = this.convertirAEstadoDonacion(nuevoEstado);
    List<Long> donacionesIds = entrega.obtenerDonaciones().stream().map(Donacion::getId).toList();
    this.clientGrpc.cambiarEstadoDonaciones(donacionesIds, nuevoEstadoDonacion, motivo);

    if (nuevoEstado == EstadoEntrega.ENTREGADA) {
      Ruta ruta = this.rutaRepository.findByEntregaId(entrega.getId().toHexString())
        .orElseThrow(() -> new ResourceNotFoundException("No se encontró a ninguna ruta con la entrega de ID: " + entrega.getId())
      );
      this.publisher.publicarNotificacionEntregaExitosa(entrega, ruta);
    } else if (nuevoEstado == EstadoEntrega.NO_RECIBIDA) {
      this.publisher.publicarNotificacionEntregaNoSatisfactoria(entrega, motivo);
    }
  }

  private Map<Ubicacion, List<Donacion>> agruparDonacionesPorUbicacion(List<DonacionEntregaDTO> entregasDelDia) {
    Map<Ubicacion, List<Donacion>> donacionesPorUbicacion = new HashMap<>();

    for (DonacionEntregaDTO dto : entregasDelDia) {
      Map<Ubicacion, Donacion> par = mapper.toEntityUbicacionDonacion(dto);
      Ubicacion ubicacion = par.keySet().iterator().next();
      Donacion donacion = par.get(ubicacion);
      donacionesPorUbicacion.computeIfAbsent(ubicacion, k -> new ArrayList<>()).add(donacion);
    }

    return donacionesPorUbicacion;
  }

  private String convertirAEstadoDonacion(EstadoEntrega estadoEntrega) {
    return switch (estadoEntrega) {
      case PENDIENTE -> "LISTA_PARA_ENTREGAR";
      case EN_TRASLADO -> "EN_TRASLADO";
      case ENTREGADA -> "ENTREGADA";
      default -> "ENTREGA_FALLIDA";
    };
  }

  private Entrega buscarPorId(String id) {
    return this.repository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("No se encontró a ninguna entrega con el ID: " + id));
  }
}