package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadUpdateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.NecesidadMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.NecesidadService;
import java.util.Optional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NecesidadServiceImpl implements NecesidadService {
  private final NecesidadRepository necesidadRepository;
  private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
  private final NecesidadMapper mapper;

  public NecesidadServiceImpl(NecesidadRepository necesidadRepository,
                              EntidadBeneficiariaRepository entidadBeneficiariaRepository, NecesidadMapper mapper) {
    this.necesidadRepository = necesidadRepository;
    this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
    this.mapper = mapper;
  }

  @Override
  public List<NecesidadResponseDTO> findAll() {
    return necesidadRepository.findAll().stream().map(this.mapper::toResponse).toList();
  }

  @Override
  public NecesidadResponseDTO findById(Long necesidadId) {
    return mapper.toResponse(necesidadRepository.findById(necesidadId).orElseThrow(IllegalArgumentException::new));
  }

  @Override
  public NecesidadResponseDTO create(NecesidadCreateRequestDTO request) {
    this.validateCreateRequest(request);
    Optional<EntidadBeneficiaria> entidad = this.entidadBeneficiariaRepository.findById(request.entidadId());

    if (entidad.isPresent()) { //TODO: agregar entidadBeneficiaria al response de necesidad
      EntidadBeneficiaria entidadReal = entidad.get();
      Necesidad necesidad = this.mapper.toEntity(request, entidadReal);
      this.necesidadRepository.save(necesidad);
      return this.mapper.toResponse(necesidad);
    } else {
      throw new ResourceNotFoundException("No se encontró a ninguna entidad beneficiaria con el ID: " + request.entidadId());
    }
  }

  @Override
  public NecesidadResponseDTO update(Long necesidadId, NecesidadUpdateRequestDTO request) {
    Necesidad necesidad = necesidadRepository.findById(necesidadId).orElseThrow(IllegalArgumentException::new);
    this.validateUpdateRequest(request);
    necesidad.cambiarDescripcion(request.descripcion());
    necesidad.cambiarPeriodo(request.periodo());
    necesidad.cambiarCantidadObjetivo(request.cantidadObjetivo());
    necesidadRepository.save(necesidad);
    return this.mapper.toResponse(necesidad);
  }

  @Override
  public void delete(Long id) {
    Necesidad necesidad = necesidadRepository.findById(id).orElseThrow(IllegalArgumentException::new);
    this.necesidadRepository.delete(necesidad);
  }

  private void validateCreateRequest(NecesidadCreateRequestDTO request) {
    if (request == null) {
      throw new BusinessException("El cuerpo de la petición es obligatorio");
    }
    if (request.entidadId() == null) {
      throw new BusinessException("La entidad es obligatoria");
    }
    if (request.subcategoria() == null) {
      throw new BusinessException("La subcategoría es obligatoria"); //TODO: verificar que se mande una subcategoria coherente y que no se caseSensitive
    }
    if (request.cantidadObjetivo() == null) {
      throw new BusinessException("La cantidad objetivo es obligatoria");
    }
    if (request.cantidadObjetivo() <= 0) {
      throw new BusinessException("La cantidad objetivo debe ser mayor a 0");
    }
    if (request.descripcion() == null || request.descripcion().isBlank()) {
      throw new BusinessException("La descripción es obligatoria");
    }
    if (request.periodo() == null) { //TODO: el periodo puede ser null, valdiar que se mande un periodo correcto y que no se caseSensitive
      throw new BusinessException("El período es obligatorio");
    }
  }

  private void validateUpdateRequest(NecesidadUpdateRequestDTO request) {
    if (request == null) throw new BusinessException("El cuerpo de la petición es obligatorio");
    if (request.descripcion() == null || request.descripcion().isBlank()) {
      throw new BusinessException("La descripción es obligatoria");
    }
    if (request.periodo() == null) {
      throw new BusinessException("El período es obligatorio");
    }
    if (request.cantidadObjetivo() == null) {
      throw new BusinessException("La cantidad objetivo es obligatoria");
    }
    if (request.cantidadObjetivo() <= 0) {
      throw new BusinessException("La cantidad objetivo debe ser mayor a 0");
    }
  }
}
