package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import static ar.edu.utn.frba.ddsi.donaciones.utils.filtros.DonacionEspecificaciones.*;

import ar.edu.utn.frba.ddsi.donaciones.clients.IncentivosRestClient;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.*;
import ar.edu.utn.frba.ddsi.donaciones.dto.landing.MetricasLandingResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.DonacionMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Foto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.StockDonaciones;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaJuridicaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.DonacionService;
import ar.edu.utn.frba.ddsi.donaciones.services.StockDonacionesProvider;

import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.DonacionEspecificaciones.*;

import ar.edu.utn.frba.ddsi.donaciones.events.DonacionEstadoCambiadoEvent;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DonacionServiceImpl implements DonacionService {

  private final DonacionRepository donacionRepository;
  private final PersonaHumanaRepository personaHumanaRepository;
  private final PersonaJuridicaRepository personaJuridicaRepository;
  private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
  private final DonacionMapper mapper;
  private final IncentivosRestClient incentivosRestClient;
  private final StockDonacionesProvider stockDonacionesProvider;
  private final ApplicationEventPublisher eventPublisher;

  @Override
  @Transactional(readOnly = true)
  public Page<DonacionResponse> getAllFiltered(FiltrosDonacion filtrosDonacion, Pageable pageable) {
    if(filtrosDonacion.getIdDonanteJuridico() != null && filtrosDonacion.getIdDonanteHumano() != null)
      throw new BusinessException("Se puede buscar por 'idDonanteHumano' o 'idDonanteJuridico', pero no por ambos.");

    return this.obtenerDonacionesFiltradas(filtrosDonacion, pageable).map(this.mapper::toResponse);
  }

  public Page<DonacionSegmentada> obtenerDonacionesFiltradas(FiltrosDonacion filtros, Pageable pageable) {
    LocalDateTime fechaInicio = (filtros.getDesde() != null) ? filtros.getDesde().atStartOfDay() : null;
    LocalDateTime fechaFinal = (filtros.getHasta() != null) ? filtros.getHasta().atTime(LocalTime.MAX) : null;

    Long idDonante = filtros.getIdDonanteHumano() != null ? filtros.getIdDonanteHumano() : filtros.getIdDonanteJuridico();
    String tipoDonante = filtros.getIdDonanteHumano() != null ? "HUMANA": "JURIDICA";

    Specification<DonacionSegmentada> spec = Specification
      .where(conIdDonante(idDonante, tipoDonante))
      .and(conCategoria(filtros.getIdCategoria()))
      .and(conSubcategoria(filtros.getIdSubcategoria()))
      .and(conNecesidad(filtros.getIdNecesidad()))
      .and(conEntidad(filtros.getIdEntidad()))
      .and(creadaDesde(fechaInicio))
      .and(creadaHasta(fechaFinal))
      .and(conEstadoActual(filtros.getEstadoDonacion()))
      .and(conTexto(filtros.getTexto()));

    return donacionRepository.findAll(spec, pageable);
  }
/*
  @Override
  @Transactional(readOnly = true)
  public List<DonacionResponse> getAllFilteredList(FiltrosDonacion filtros) {
    if(filtros.getIdDonanteJuridico() != null && filtros.getIdDonanteHumano() != null)
      throw new BusinessException("Se puede buscar por 'idDonanteHumano' o 'idDonanteJuridico', pero no por ambos.");

    return this.obtenerDonacionesFiltradas(filtros).stream().map(this.mapper::toResponse).toList();
  }

  public List<DonacionSegmentada> obtenerDonacionesFiltradas(FiltrosDonacion filtros) {
    LocalDateTime fechaInicio = (filtros.getDesde() != null) ? filtros.getDesde().atStartOfDay() : null;
    LocalDateTime fechaFinal = (filtros.getHasta() != null) ? filtros.getHasta().atTime(LocalTime.MAX) : null;

    Long idDonante = filtros.getIdDonanteHumano() != null ? filtros.getIdDonanteHumano() : filtros.getIdDonanteJuridico();
    String tipoDonante = filtros.getIdDonanteHumano() != null ? "HUMANA": "JURIDICA";

    Specification<DonacionSegmentada> spec = Specification
      .where(conIdDonante(idDonante, tipoDonante))
      .and(conCategoria(filtros.getIdCategoria()))
      .and(conSubcategoria(filtros.getIdSubcategoria()))
      .and(conNecesidad(filtros.getIdNecesidad()))
      .and(conEntidad(filtros.getIdEntidad()))
      .and(creadaDesde(fechaInicio))
      .and(creadaHasta(fechaFinal))
      .and(conEstadoActual(filtros.getEstadoDonacion()))
      .and(conTexto(filtros.getTexto()));

    return donacionRepository.findAll(spec);
  }*/


  @Override
  @Transactional(readOnly = true)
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
  @Transactional //Integracion con servicio externo con escritura a base de datos
  public DonacionResponse updateById(Long id, DonacionUpdateRequest request) {
    DonacionSegmentada donacionModificada;
    if(request.nuevoEstado() != null) {
      donacionModificada = this.actualizarEstadoDonacion(id, request.nuevoEstado(), request.motivo());
      if (donacionModificada.estadoActual().getEstadoDonacion() == EstadoDonacion.ENTREGADA)
        this.incentivosRestClient.enviarDonaciones(new NovedadDonacionesDTO(Collections.singletonList(donacionModificada.getId())));

    } else {
      donacionModificada = this.buscarPorId(id);
      if (donacionModificada.estadoActual().getEstadoDonacion() != EstadoDonacion.ENTREGADA)
        throw new BusinessException("No se puede adjuntar una foto para una donación que no fue recibida - ID : " + id);
      Foto fotoConfirmada = new Foto(request.urlFoto(), donacionModificada.generarDescripcion());
      donacionModificada.setFoto(fotoConfirmada);
      donacionRepository.save(donacionModificada);

    }
    this.eventPublisher.publishEvent(new DonacionEstadoCambiadoEvent(id, donacionModificada.estadoActual().getEstadoDonacion()));
    return this.mapper.toResponse(donacionModificada);
  }

  @Override
  @Transactional //Integracion con servicio externo con multiples escrituras a base de datos
  public List<DonacionResponse> cambiarEstadoDonacionesPorId(CambioEstadoDonacionesRequest request) {
    List<Long> donacionesIds = request.donacionesIds();
    List<DonacionSegmentada> donacionesModificadas = this.actualizarMultiplesEstadosDeDonaciones(donacionesIds,request.nuevoEstado(), request.motivo());
    if (Objects.equals(request.nuevoEstado(), String.valueOf(EstadoDonacion.ENTREGADA))) {
      this.incentivosRestClient.enviarDonaciones(new NovedadDonacionesDTO(donacionesIds));
    }
    return donacionesModificadas.stream().map(this.mapper::toResponse).toList();
  }

  @Override
  @Transactional
  public void delete(Long id) {
    DonacionSegmentada donacionABorrar = this.buscarPorId(id);
    this.donacionRepository.delete(donacionABorrar);
    this.eventPublisher.publishEvent(new DonacionEstadoCambiadoEvent(id, null));
  }

  @Override
  public MetricasDonacionesResponse obtenerMetricas(LocalDate desde, LocalDate hasta) {
      LocalDateTime fechaInicio = (desde != null) ? desde.atStartOfDay() : null;
      LocalDateTime fechaFinal = (hasta != null) ? hasta.atTime(LocalTime.MAX) : null;
  
      Specification<DonacionSegmentada> baseSpec = Specification
          .where(creadaDesde(fechaInicio))
          .and(creadaHasta(fechaFinal));
  
      long total = donacionRepository.count(baseSpec);
      long entregadas = donacionRepository.count(baseSpec.and(conEstadoActual(EstadoDonacion.ENTREGADA)));
      
      StockDonaciones stock = stockDonacionesProvider.obtenerStock();
      long enDeposito = stock.enDeposito();
      long vencidas = stock.vencidas();

      double porcentajeEntregadas = total > 0 ? Math.round(((double) entregadas / total * 100.0) * 10.0) / 10.0 : 0.0;
  
      return new MetricasDonacionesResponse(total, entregadas, enDeposito, vencidas, porcentajeEntregadas);
  }

  @Override
  @Transactional(readOnly = true)
  @Cacheable(value = "metricasLanding")
  public MetricasLandingResponse obtenerMetricasLanding() {
    LocalDateTime unAnioAtras = LocalDateTime.now().minusYears(1);
    LocalDateTime haceTreintaDias = LocalDate.now().minusDays(30).atStartOfDay();
    long donacionesUltimoAnio = this.donacionRepository.count(creadaDesde(unAnioAtras));
    long donantesHumanos = this.personaHumanaRepository.count();
    long donantesJuridicos = this.personaJuridicaRepository.count();
    long entidadesAliadas = this.entidadBeneficiariaRepository.count();
    var donacionesDestacadas = this.donacionRepository.findTopDonacionesImpacto(
      haceTreintaDias,
      org.springframework.data.domain.PageRequest.of(0, 3)
    );

    return new MetricasLandingResponse(
      donacionesUltimoAnio,
      donantesHumanos + donantesJuridicos,
      entidadesAliadas,
      donacionesDestacadas
    );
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
      this.eventPublisher.publishEvent(new DonacionEstadoCambiadoEvent(
          donacion.getId(),
          donacion.estadoActual().getEstadoDonacion()
      ));
    }
    this.donacionRepository.saveAll(donaciones);
  return donaciones;
  }

}




