package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import static ar.edu.utn.frba.ddsi.donaciones.utils.filtros.NecesidadEspecificaciones.*;
import static ar.edu.utn.frba.ddsi.donaciones.utils.filtros.DonacionEspecificaciones.*;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadUpdateRequest;
import ar.edu.utn.frba.ddsi.common.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.common.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.NecesidadMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Periodo;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.SubcategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.NecesidadService;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosNecesidades;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.time.LocalDate;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class NecesidadServiceImpl implements NecesidadService {
  private final NecesidadRepository necesidadRepository;
  private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
  private final DonacionRepository donacionRepository;
  private final NecesidadMapper mapper;
  private final SubcategoriaRepository subcategoriaRepository;
  private final MeterRegistry meterRegistry;

  @Override
  public Page<NecesidadResponse> findAll(Pageable pageable) {
    return necesidadRepository.findAll(pageable).map(this.mapper::toResponse);
  }

  @Override
  public NecesidadResponse findById(Long necesidadId) {
    return mapper.toResponse(this.buscarPorId(necesidadId));
  }

  @Override
  public NecesidadResponse create(NecesidadCreateRequest request) {
    EntidadBeneficiaria entidad = this.entidadBeneficiariaRepository.findById(request.entidadId())
        .orElseThrow(()-> new ResourceNotFoundException("No se encontró a ninguna entidad beneficiaria con el ID: " + request.entidadId()));
    Subcategoria subcategoria = this.subcategoriaRepository.findById(request.subcategoriaId())
        .orElseThrow(()-> new ResourceNotFoundException("No se encontró a ninguna subcategoria con el ID: " + request.entidadId()));;

    Necesidad necesidad = this.mapper.toEntity(request, entidad, subcategoria);
    this.necesidadRepository.save(necesidad);
    String periodo = necesidad.getPeriodo() != null ? necesidad.getPeriodo().name() : "UNICA";
    this.meterRegistry.counter("donatrack.necesidades.creadas", "periodo", periodo).increment();
    log.info("Necesidad creada | necesidadId={} entidadId={} subcategoriaId={} periodo={} cantidadObjetivo={}",
        necesidad.getId(), entidad.getId(), subcategoria.getId(), periodo, necesidad.getCantidadObjetivo());
    return this.mapper.toResponse(necesidad);
  }

  @Override
  public NecesidadResponse update(Long necesidadId, NecesidadUpdateRequest request) {
    Necesidad necesidad = this.buscarPorId(necesidadId);
    necesidad.cambiarDescripcion(request.descripcion());
    necesidad.cambiarPeriodo(Periodo.valueOf(request.periodo()));
    necesidad.cambiarCantidadObjetivo(request.cantidadObjetivo());
    necesidadRepository.save(necesidad);
    return this.mapper.toResponse(necesidad);
  }

  @Override
  public void delete(Long id) {
    Necesidad necesidad = this.buscarPorId(id);
    if (necesidad.getProgresoObjetivo() > 0) {
      throw new ConflictException("No se puede borrar una necesidad que ya tiene donaciones asignadas");
    }
    this.necesidadRepository.delete(necesidad);
  }
  @Override
  @Transactional
  public int evaluacionDiariaNecesidadesVencidas() {
    FiltrosNecesidades filtros = new FiltrosNecesidades();
    filtros.setEsRecurrente(true);
    filtros.setFechaVencimiento(LocalDate.now().minusDays(1));
    Specification<Necesidad> spec = Specification
        .where(esRecurrente(filtros.getEsRecurrente()))
        .and(conFechaVencimiento(filtros.getFechaVencimiento()))
        .and(estaActiva());
    List<Necesidad> necesidades = this.necesidadRepository.findAll(spec);
    for (Necesidad necesidad : necesidades){
      necesidad.setFechaFinal(necesidad.getFechaVencimiento());
      this.necesidadRepository.save(necesidad);
      this.necesidadRepository.save(
          new Necesidad(
              necesidad.getSubcategoria(),
              necesidad.getDescripcion(),
              necesidad.getPeriodo(),
              necesidad.getCantidadObjetivo(),
              necesidad.getEntidadBeneficiaria()
          )
      );
    }
    log.info("Evaluación de necesidades recurrentes vencidas ejecutada | renovadas={}", necesidades.size());
    return necesidades.size();
  }

  private Necesidad buscarPorId(Long id) {
    return this.necesidadRepository.findById(id).orElseThrow(() ->
        new ResourceNotFoundException("No se encontro una necesidad con id: " + id));
  }


  private Map<Long, Integer> cantidadesSegunNecesidades() {
    List<Necesidad> necesidades = this.necesidadRepository.findAll();
    return necesidades.stream().collect(Collectors.toMap(
        Necesidad::getId,
        this::contarDonacionesAsociadasANecesidad
    ));
  }

  private Integer contarDonacionesAsociadasANecesidad(Necesidad necesidad) {
    //return this.donacionRepository.cantidadDeBienesAsignadosANecesidad(necesidad.getId());
    FiltrosDonacion filtroNecesidad = new FiltrosDonacion();
    filtroNecesidad.setIdNecesidad(necesidad.getId());
    Specification<DonacionSegmentada> spec = Specification
        .where(conNecesidad(filtroNecesidad.getIdNecesidad()));
    return this.donacionRepository.findAll(spec)
        .stream()
        .mapToInt(DonacionSegmentada::obtenerCantidadTotal)
        .sum();
  }
}
