package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import static ar.edu.utn.frba.ddsi.donaciones.utils.filtros.DonacionEspecificaciones.*;

import ar.edu.utn.frba.ddsi.donaciones.clients.IncentivosRestClient;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.*;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.DonacionMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.DonacionService;

import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.DonacionEspecificaciones.*;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Service
public class DonacionServiceImpl implements DonacionService {
  private final DonacionRepository donacionRepository;
  private final DonacionMapper mapper;
  private final IncentivosRestClient incentivosRestClient;

  public DonacionServiceImpl(DonacionRepository donacionRepository, DonacionMapper mapper, IncentivosRestClient incentivosRestClient) {
    this.donacionRepository = donacionRepository;
    this.mapper = mapper;
    this.incentivosRestClient = incentivosRestClient;
  }

  @Override
  public List<DonacionResponse> getAll() {
    return this.donacionRepository.findAll().stream().map(this.mapper::toResponse).toList();

  }

  @Override
  public DonacionResponse getById(Long id) {
    return this.mapper.toResponse(this.buscarPorId(id));
  }

  @Override
  public List<DonacionResponse> getAllByIds(List<Long> ids) {
    return this.donacionRepository.findAllById(ids).stream().map(this.mapper::toResponse).toList();
  }

  @Override
  public DonacionResponse cambiarEstadoDonacionPorId(Long idDonacion, CambioEstadoDonacionRequest request) {
    this.validateUpdateRequest(request);
    DonacionSegmentada donacionModificada = this.actualizarEstadoDonacion(idDonacion, request.nuevoEstado(), request.motivo());

    if (donacionModificada.estadoActual().getEstadoDonacion() == EstadoDonacion.ENTREGADA)
      this.incentivosRestClient.enviarDonaciones(new NovedadDonacionesDTO(Collections.singletonList(donacionModificada.getId())));

    return this.mapper.toResponse(donacionModificada);
  }

  @Override
  public List<DonacionResponse> cambiarEstadoDonacionesPorId(CambioEstadoDonacionesRequest request) {
    List<Long> donacionesIds = request.donacionesIds();
    List<DonacionSegmentada> donacionesModificadas = new ArrayList<>();

    for(Long id : donacionesIds){
      DonacionSegmentada donacionModificada = this.actualizarEstadoDonacion(id, request.nuevoEstado(), request.motivo());
      donacionesModificadas.add(donacionModificada);
    }

    if (Objects.equals(request.nuevoEstado(), String.valueOf(EstadoDonacion.ENTREGADA)))
      this.incentivosRestClient.enviarDonaciones(new NovedadDonacionesDTO(donacionesIds));

    return donacionesModificadas.stream().map(this.mapper::toResponse).toList();
  }

  @Override
  public void delete(Long idDonacion) {
    DonacionSegmentada donacionABorrar = this.buscarPorId(idDonacion);
    this.donacionRepository.delete(donacionABorrar);
  }

  private DonacionSegmentada actualizarEstadoDonacion(Long idDonacion, String nuevoEstado, String motivo) {
    DonacionSegmentada donacionModificada = this.buscarPorId(idDonacion);
    EstadoDonacion estado = EstadoDonacion.valueOf(nuevoEstado);
    donacionModificada.cambiarEstado(estado, motivo);
    this.donacionRepository.save(donacionModificada);
    return donacionModificada;
  }

  private DonacionSegmentada buscarPorId(Long id) {
    return this.donacionRepository.findById(id)
        .orElseThrow(() -> new IllegalArgumentException("No se encontró a ninguna donacion con el ID: " + id));
  }

  @Override
  public Long getIdDonantePorId(Long idDonacion) {
    return this.buscarPorId(idDonacion).obtenerIdDonante();
  }

  @Override
  public List<DonacionResponse> getAllFiltered(FiltrosDonacion filtros) {
    //return donacionRepository.getAllFiltered(filtros).stream().map(donacionSegmentada -> this.mapper.toResponse(donacionSegmentada)).toList();
    return this.obtenerDonacionesFiltradas(filtros).stream().map(this.mapper::toResponse).toList();
  }

  public List<DonacionSegmentada> obtenerDonacionesFiltradas(FiltrosDonacion filtros) {
    LocalDateTime fechaInicio = (filtros.getDesde() != null) ? filtros.getDesde().atStartOfDay() : null;
    LocalDateTime fechaFinal = (filtros.getHasta() != null) ? filtros.getHasta().atTime(LocalTime.MAX) : null;
    Long IdDonante = filtros.getIdDonanteHumano() != null ? filtros.getIdDonanteHumano() : filtros.getIdDonanteJuridico();
    // Encadenamos todas las specifications como piezas de Lego
    Specification<DonacionSegmentada> spec = Specification
        .where(conIdDonante(IdDonante))
        .and(conSubcategoria(filtros.getIdSubcategoria()))
        .and(conNecesidad(filtros.getIdNecesidad()))
        .and(conEntidad(filtros.getIdEntidad()))
        .and(creadaDesde(fechaInicio))
        .and(creadaHasta(fechaFinal))
        .and(conEstadoActual(filtros.getEstadoDonacion()));

    // La BD hace el 100% del trabajo y devuelve exactamente lo que necesitas
    return donacionRepository.findAll(spec);
  }


  private void validateUpdateRequest(CambioEstadoDonacionRequest request) {
    if (request == null) throw new BusinessException("El cuerpo de la petición es obligatorio");
    if (request.nuevoEstado() == null)
      throw new BusinessException("El nuevo estado es obligatorio.");
    if (request.motivo() == null || request.motivo().isBlank())
      throw new BusinessException("Debe proporcionar un motivo para el cambio.");
  }
}