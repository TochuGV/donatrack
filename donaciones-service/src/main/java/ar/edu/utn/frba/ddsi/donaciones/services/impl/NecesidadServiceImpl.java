package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import static ar.edu.utn.frba.ddsi.donaciones.utils.filtros.NecesidadEspecificaciones.*;
import static ar.edu.utn.frba.ddsi.donaciones.utils.filtros.DonacionEspecificaciones.*;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadUpdateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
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
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NecesidadServiceImpl implements NecesidadService {
  private final NecesidadRepository necesidadRepository;
  private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
  private final DonacionRepository donacionRepository;
  private final NecesidadMapper mapper;
  private final SubcategoriaRepository subcategoriaRepository;

  public NecesidadServiceImpl(NecesidadRepository necesidadRepository,
                              EntidadBeneficiariaRepository entidadBeneficiariaRepository, DonacionRepository donacionRepository, NecesidadMapper mapper, SubcategoriaRepository subcategoriaRepository) {
    this.necesidadRepository = necesidadRepository;
    this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
    this.donacionRepository = donacionRepository;
    this.mapper = mapper;
    this.subcategoriaRepository = subcategoriaRepository;
  }

  @Override
  public List<NecesidadResponseDTO> findAll() {
    return necesidadRepository.findAll().stream().map(this.mapper::toResponse).toList();
  }

  @Override
  public NecesidadResponseDTO findById(Long necesidadId) {
    return mapper.toResponse(necesidadRepository.
        findById(necesidadId).orElseThrow(() -> new ResourceNotFoundException("No se encontró a ninguna necesidad con el ID: " + necesidadId)));
  }

  @Override
  public NecesidadResponseDTO create(NecesidadCreateRequestDTO request) {
    this.validateCreateRequest(request);
    Optional<EntidadBeneficiaria> entidad = this.entidadBeneficiariaRepository.findById(request.entidadId());
    Optional<Subcategoria> subcategoria = this.subcategoriaRepository.findById(request.subcategoriaId());

    if (entidad.isEmpty())
      throw new ResourceNotFoundException("No se encontró a ninguna entidad beneficiaria con el ID: " + request.entidadId());
    if (subcategoria.isEmpty())
      throw new ResourceNotFoundException("No se encontró a ninguna subcategoria con el ID: " + request.subcategoriaId());

    Subcategoria subcategoriaReal = subcategoria.get();
    EntidadBeneficiaria entidadReal = entidad.get();
    Necesidad necesidad = this.mapper.toEntity(request, entidadReal, subcategoriaReal);
    this.necesidadRepository.save(necesidad);
    return this.mapper.toResponse(necesidad);
  }

  @Override
  public NecesidadResponseDTO update(Long necesidadId, NecesidadUpdateRequestDTO request) {
    Necesidad necesidad = necesidadRepository.findById(necesidadId).orElseThrow(IllegalArgumentException::new);
    this.validateUpdateRequest(request);
    necesidad.cambiarDescripcion(request.descripcion());
    necesidad.cambiarPeriodo(Periodo.valueOf(request.periodo()));
    necesidad.cambiarCantidadObjetivo(request.cantidadObjetivo());
    necesidadRepository.save(necesidad);
    return this.mapper.toResponse(necesidad);
  }

  @Override
  public void delete(Long id) {
    Necesidad necesidad = necesidadRepository.findById(id).orElseThrow(() ->
        new ResourceNotFoundException("No se encontro una necesidad con id: " + id));
    this.necesidadRepository.delete(necesidad);
  }

  @Override
  public void evaluacionDiariaNecesidadesVencidas() {
    //FiltrosNecesidades filtros = new FiltrosNecesidades(null, null, true, true, LocalDate.now().minusDays(1), null);
    FiltrosNecesidades filtros = new FiltrosNecesidades();
    filtros.setEsRecurrente(true);
    filtros.setFechaVencimiento(LocalDate.now().minusDays(1));
    Specification<Necesidad> spec = Specification
        .where(esRecurrente(filtros.getEsRecurrente()))
        .and(conFechaVencimiento(filtros.getFechaVencimiento()));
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

  private void validateCreateRequest(NecesidadCreateRequestDTO request) {
    List<String> periodos = List.of("DIARIO", "SEMANAL", "MENSUAL", "ANUAL");
    if (request == null)
      throw new BusinessException("El cuerpo de la petición es obligatorio");
    if (request.entidadId() == null)
      throw new BusinessException("La entidad es obligatoria");
    if (request.subcategoriaId() == null)
      throw new BusinessException("La subcategoría es obligatoria");
    if (request.cantidadObjetivo() == null)
      throw new BusinessException("La cantidad objetivo es obligatoria");
    if (request.cantidadObjetivo() <= 0)
      throw new BusinessException("La cantidad objetivo debe ser mayor a 0");
    if (request.descripcion() == null || request.descripcion().isBlank())
      throw new BusinessException("La descripción es obligatoria");
    if (request.periodo() != null && !periodos.contains(request.periodo().toUpperCase()))
      throw new BusinessException("El período no es valido");
  }

  private void validateUpdateRequest(NecesidadUpdateRequestDTO request) {
    if (request == null) throw new BusinessException("El cuerpo de la petición es obligatorio");
    if (request.descripcion() == null || request.descripcion().isBlank())
      throw new BusinessException("La descripción es obligatoria");
    if (request.periodo() == null) throw new BusinessException("El período es obligatorio");
    if (request.cantidadObjetivo() == null)
      throw new BusinessException("La cantidad objetivo es obligatoria");
    if (request.cantidadObjetivo() <= 0)
      throw new BusinessException("La cantidad objetivo debe ser mayor a 0");
  }
}
