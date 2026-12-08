package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.common.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.logistica.dto.viaje.ViajeResponse;
import ar.edu.utn.frba.ddsi.logistica.events.CalculoUbicacionMock;
import ar.edu.utn.frba.ddsi.logistica.mappers.ViajeMapper;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Ubicacion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.viaje.Viaje;
import ar.edu.utn.frba.ddsi.logistica.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Parada;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.CamionRepository;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.EntregaRepository;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.ViajeRepository;
import ar.edu.utn.frba.ddsi.logistica.services.ViajeService;
import java.util.ArrayList;
import java.util.Collections;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class ViajeServiceImpl implements ViajeService {
  private final ViajeRepository repository;
  private final EntregaRepository entregaRepository;
  private final CamionRepository camionRepository;
  private final ViajeMapper mapper;
  private final CalculoUbicacionMock calculoUbicacion;

  @Override
  public Page<ViajeResponse> getAll(Boolean activo, Long entidadId, Long humanoId, Long juridicaId, Pageable pageable) {
    long idsInformados = Stream.of(entidadId, humanoId, juridicaId)
        .filter(Objects::nonNull)
        .count();

    if (idsInformados > 1) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST,
          "Solo se puede informar uno entre entidadId, humanoId y juridicaId."
      );
    }

    //Sin filtros
    if (activo == null && idsInformados == 0) {
      return this.repository.findAll(pageable).map(this.mapper::toResponse);
    }

    //Con filtros
    List<ViajeResponse> filtrados = this.repository.findAll().stream()
        .filter(viaje -> activo == null || viaje.isActivo() == activo)
        .filter(viaje -> idsInformados == 0 || this.coincideId(viaje, activo, entidadId, humanoId, juridicaId))
        .map(this.mapper::toResponse)
        .toList();

    int start = (int) pageable.getOffset();
    int end = Math.min((start + pageable.getPageSize()), filtrados.size());

    // Evita errores de subList si el offset supera el tamaño de la lista
    List<ViajeResponse> contenidoPagina = start <= end ? filtrados.subList(start, end) : Collections.emptyList();

    return new PageImpl<>(contenidoPagina, pageable, filtrados.size());
  }

  @Override
  public List<ViajeResponse> getAllByEntregasIds(List<String> ids){
    return this.findViajesByEntregasIds(ids).stream().map(mapper::toResponse).toList();
  }

  @Override
  public List<ViajeResponse> getAllByDonacionesIds(List<Long> ids){
    List<String> idsEntregas = new ArrayList<>();
    for(Long id: ids){
      String idEntrega = entregaRepository.findByDonacionId(id)
          .orElseThrow(() -> new ResourceNotFoundException("Entrega no encontrada"));
      if(idsEntregas.contains(idEntrega)){continue;}
      idsEntregas.add(idEntrega);
    }
    return this.findViajesByEntregasIds(idsEntregas).stream().map(mapper::toResponse).toList();
  }


  @Override
  public ViajeResponse getById(String id) {
    Viaje viaje = this.repository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("No se encontró ningún viaje con el ID: " + id));
    return this.mapper.toResponse(viaje);
  }

  @Override
  public ViajeResponse getByPatente(String patente) {
    return this.mapper.toResponse(this.findViajeActivoByPatente(patente));
  }

  @Override
  public void actualizarViaje(String patente, Ubicacion nuevaUbicacion) {
    Viaje viaje = this.findViajeActivoByPatente(patente);
    viaje.actualizarUbicacion(nuevaUbicacion);
    Ubicacion proximaParada = viaje.obtenerProximaParada();
    if (proximaParada != null && this.calculoUbicacion.llegoA(nuevaUbicacion, proximaParada)) {
      viaje.avanzarParada();
    }
    this.repository.save(viaje);
  }

  private List<Viaje> findViajesByEntregasIds(List<String> ids) {
    List<Viaje> viajes = new ArrayList<>();
    for(String id: ids){
      Viaje viaje = this.repository.findByEntregaId(id).orElseThrow(
          () -> new ResourceNotFoundException("Entrega no encontrada")
      );
      if (viajes.contains(viaje)) continue;
      viajes.add(viaje);
    }
    return viajes;
  }

  private Viaje findViajeActivoByPatente(String patente) {
    Camion camion = this.camionRepository.findByPatente(patente)
        .orElseThrow(() -> new ResourceNotFoundException("No se encontró ningún camión con patente: " + patente));

    return this.repository.findAllActivos().stream()
        .filter(Viaje::isActivo)
        .filter(viaje -> viaje.getRuta() != null && viaje.getRuta().getCamionAsociado() != null)
        .filter(viaje -> camion.getId().equals(viaje.getRuta().getCamionAsociado().getId()))
        .findFirst()
        .orElseThrow(() -> new ResourceNotFoundException(
            "No se encontró ningún viaje activo para la patente: " + patente));
  }

  private boolean coincideId(Viaje viaje, Boolean activo, Long entidadId, Long humanoId, Long juridicaId) {
    boolean soloEnTraslado = Boolean.TRUE.equals(activo);
    return obtenerDonaciones(viaje, soloEnTraslado).anyMatch(donacion ->
        (entidadId != null && entidadId.equals(donacion.getIdEntidad()))
            || (humanoId != null && humanoId.equals(donacion.getIdDonanteHumano()))
            || (juridicaId != null && juridicaId.equals(donacion.getIdDonanteJuridico()))
    );
  }

  private Stream<Donacion> obtenerDonaciones(Viaje viaje, boolean soloEnTraslado) {
    if (viaje.getRuta() == null || viaje.getRuta().getParadas() == null) {
      return Stream.empty();
    }
    return viaje.getRuta().getParadas().stream()
        .map(Parada::getEntregaAsociada)
        .filter(Objects::nonNull)
        .filter(entrega -> !soloEnTraslado
            || (entrega.estadoActual() != null && entrega.estadoActual().getEstadoEntrega() == EstadoEntrega.EN_TRASLADO))
        .flatMap(entrega -> entrega.obtenerDonaciones().stream());
  }
}

