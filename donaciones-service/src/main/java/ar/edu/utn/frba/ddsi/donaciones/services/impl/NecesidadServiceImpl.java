package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadUpdateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.mappers.NecesidadesMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.NecesidadService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NecesidadServiceImpl implements NecesidadService {
  private final NecesidadesMapper mapper;
  private final EntidadBeneficiariaRepository entidadBeneficiariaRepositorio;
  private final NecesidadRepository necesidadRepository;

  public NecesidadServiceImpl(NecesidadesMapper mapper, EntidadBeneficiariaRepository entidadBeneficiariaRepositorio,
                              NecesidadRepository necesidadRepository) {
    this.mapper = mapper;
    this.entidadBeneficiariaRepositorio = entidadBeneficiariaRepositorio;
    this.necesidadRepository = necesidadRepository;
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
    EntidadBeneficiaria entidad = entidadBeneficiariaRepositorio.findById(request.entidadId());
    Necesidad necesidad = this.mapper.toEntity(request, entidad);
    this.necesidadRepository.save(necesidad);
    return this.mapper.toResponse(necesidad);

  }

  @Override
  public NecesidadResponseDTO update(Long necesidadId, NecesidadUpdateRequestDTO request) {

    Necesidad necesidad = necesidadRepository.findById(necesidadId).orElseThrow(IllegalArgumentException::new);
    this.validateUpdateRequest(request);// al agregar esto supongo que las mini validaciones de que venga algo null se van
    if (request.descripcion() != null) {
      necesidad.cambiarDescripcion(request.descripcion());
    }

    if (request.periodo() != null) {
      necesidad.cambiarPeriodo(request.periodo());
    }

    if (request.cantidadObjetivo() != null) {
      necesidad.cambiarCantidadObjetivo(request.cantidadObjetivo());
    }

    necesidadRepository.save(necesidad);
    return this.mapper.toResponse(necesidad);

  }

  @Override
  public void delete(Long id) {
    Necesidad necesidad = necesidadRepository.findById(id).orElseThrow(IllegalArgumentException::new);
    this.necesidadRepository.delete(necesidad.getNecesidadId());
  }

  private void validateCreateRequest(NecesidadCreateRequestDTO request) {
    if (request == null) {throw new BusinessException("El cuerpo de la petición es obligatorio");}
    if (request.entidadId() == null) {throw new BusinessException("La entidad es obligatoria");}
    if (request.subCategoria() == null) {throw new BusinessException("La subcategoría es obligatoria");}
    if (request.cantidadObjetivo() == null) {throw new BusinessException("La cantidad objetivo es obligatoria");}
    if (request.cantidadObjetivo() <= 0) {throw new BusinessException("La cantidad objetivo debe ser mayor a 0");}
    if (request.descripcion() == null || request.descripcion().isBlank()) {throw new BusinessException("La descripción es obligatoria");}
    if (request.periodo() == null) {throw new BusinessException("El período es obligatorio");}
  }

  private void validateUpdateRequest(NecesidadUpdateRequestDTO request) {
    if (request == null) throw new BusinessException("El cuerpo de la petición es obligatorio");
    if (request.descripcion() == null || request.descripcion().isBlank()) {throw new BusinessException("La descripción es obligatoria");}
    if (request.periodo() == null) {throw new BusinessException("El período es obligatorio");}
    if (request.cantidadObjetivo() == null) {throw new BusinessException("La cantidad objetivo es obligatoria");}
    if (request.cantidadObjetivo() <= 0) {throw new BusinessException("La cantidad objetivo debe ser mayor a 0");}
  }
}
