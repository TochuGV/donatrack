package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.clients.IncentivosRestClient;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.*;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.DonacionMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.DonacionService;

import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.DonacionEspecificaciones.*;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class DonacionServiceImpl implements DonacionService {
  private final DonacionRepository donacionRepository;
  private final DonacionMapper mapper;
  private final IncentivosRestClient incentivosRestClient;

  @Override
  public List<DonacionResponse> getAll() {
    return this.donacionRepository.findAll().stream().map(this.mapper::toResponse).toList();
  }
  /* // TODO: Averiguar si se puede combinar este método con el de arriba.
  @Override
  public List<DonacionResponse> getAllFiltered(FiltrosDonacion filtros) {
    //return donacionRepository.getAllFiltered(filtros).stream().map(donacionSegmentada -> this.mapper.toResponse(donacionSegmentada)).toList();
    return this.obtenerDonacionesFiltradas(filtros).stream().map(this.mapper::toResponse).toList();
  }

  public List<DonacionSegmentada> obtenerDonacionesFiltradas(FiltrosDonacion filtros) {
    LocalDateTime fechaInicio = (filtros.getDesde() != null) ? filtros.getDesde().atStartOfDay() : null;
    LocalDateTime fechaFinal = (filtros.getHasta() != null) ? filtros.getHasta().atTime(LocalTime.MAX) : null;
    Long IdDonante = filtros.getIdDonanteHumano() != null ? filtros.getIdDonanteHumano() : filtros.getIdDonanteJuridico();

    Specification<DonacionSegmentada> spec = Specification
      .where(conIdDonante(IdDonante))
      .and(conSubcategoria(filtros.getIdSubcategoria()))
      .and(conNecesidad(filtros.getIdNecesidad()))
      .and(conEntidad(filtros.getIdEntidad()))
      .and(creadaDesde(fechaInicio))
      .and(creadaHasta(fechaFinal))
      .and(conEstadoActual(filtros.getEstadoDonacion()));

    return donacionRepository.findAll(spec);
  }
  */

  @Override
  public DonacionResponse getById(Long id) {
    return this.mapper.toResponse(this.buscarPorId(id));
  }

  @Override
  public List<DonacionResponse> getAllById(List<Long> ids) {
    //return this.donacionRepository.findAllById(ids).stream().map(this.mapper::toResponse).toList();

    return this.buscarMultiplesPorId(ids).stream()
        .map(this.mapper::toResponse)
        .toList();
  }

  @Override
  public DonacionResponse cambiarEstadoDonacionPorId(Long id, CambioEstadoDonacionRequest request) {
    DonacionSegmentada donacionModificada = this.actualizarEstadoDonacion(id, request.nuevoEstado(), request.motivo());

    if (donacionModificada.estadoActual().getEstadoDonacion() == EstadoDonacion.ENTREGADA)
      this.incentivosRestClient.enviarDonaciones(new NovedadDonacionesDTO(Collections.singletonList(donacionModificada.getId())));

    return this.mapper.toResponse(donacionModificada);
  }

  @Override
  public List<DonacionResponse> cambiarEstadoDonacionesPorId(CambioEstadoDonacionesRequest request) {
    List<Long> donacionesIds = request.donacionesIds();
    List<DonacionSegmentada> donacionesModificadas = this.actualizarMultiplesEstadosDeDonaciones(donacionesIds,request.nuevoEstado(), request.motivo());
    if (Objects.equals(request.nuevoEstado(), String.valueOf(EstadoDonacion.ENTREGADA)))
      this.incentivosRestClient.enviarDonaciones(new NovedadDonacionesDTO(donacionesIds));

    return donacionesModificadas.stream().map(this.mapper::toResponse).toList();
  }

  @Override
  public void delete(Long id) {
    DonacionSegmentada donacionABorrar = this.buscarPorId(id);
    this.donacionRepository.delete(donacionABorrar);
  }

  private DonacionSegmentada buscarPorId(Long id) {
    return this.donacionRepository.findById(id)
      .orElseThrow(() -> new ResourceNotFoundException("No se encontró a ninguna donacion con el ID: " + id));
  }

  private List<DonacionSegmentada> buscarMultiplesPorId(List<Long> ids) {
    List<DonacionSegmentada> donacionesEncontradas = this.donacionRepository.findAllById(ids);
    List<Long> idsUnicos = ids.stream().distinct().toList();
    if (donacionesEncontradas.size() != idsUnicos.size()) {

      List<Long> idsEncontrados = donacionesEncontradas.stream()
          .map(DonacionSegmentada::getId)
          .toList();

      List<Long> idsFaltantes = idsUnicos.stream()
          .filter(id -> !idsEncontrados.contains(id))
          .toList();

      throw new ResourceNotFoundException("No se encontraron las donaciones con los siguientes IDs: " + idsFaltantes);
    }
    return donacionesEncontradas;
  }

  private DonacionSegmentada actualizarEstadoDonacion(Long id, String nuevoEstado, String motivo) {
    DonacionSegmentada donacionModificada = this.buscarPorId(id);
    EstadoDonacion estado = EstadoDonacion.valueOf(nuevoEstado);
    donacionModificada.cambiarEstado(estado, motivo);
    this.donacionRepository.save(donacionModificada);
    return donacionModificada;
  }


  private List<DonacionSegmentada> actualizarMultiplesEstadosDeDonaciones(List<Long> ids, String nuevoEstado, String motivo) {
    List <DonacionSegmentada> donaciones = this.buscarMultiplesPorId(ids).stream().toList();
    EstadoDonacion estado = EstadoDonacion.valueOf(nuevoEstado);

    List<String> transicionesInvalidas = new ArrayList<>();
    for(DonacionSegmentada donacion : donaciones){
      EstadoDonacion estadoActual = donacion.estadoActual().getEstadoDonacion();

      if (!estadoActual.puedeTransicionarA(estado)) {
        transicionesInvalidas.add(String.format("Id %d (de %s a %s)",
            donacion.getId(), estadoActual.name(), estado.name()));
      }
    }
    if (!transicionesInvalidas.isEmpty()) {
      throw new BusinessException("Transiciones inválidas detectadas. No se aplicaron cambios: "
          + String.join(", ", transicionesInvalidas));
    }
    for (DonacionSegmentada donacion : donaciones) {
      donacion.cambiarEstado(estado, motivo);
    }
    this.donacionRepository.saveAll(donaciones);
  return donaciones;
  }

}