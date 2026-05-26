package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaUpdateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.RepresentanteDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.EntidadBeneficiariaMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.EntidadBeneficiariaService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EntidadBeneficiariaServiceImpl implements EntidadBeneficiariaService {
  private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
  private final NecesidadRepository necesidadRepository;
  private final EntidadBeneficiariaMapper mapper;

  public EntidadBeneficiariaServiceImpl(EntidadBeneficiariaRepository entidadBeneficiariaRepository, NecesidadRepository necesidadRepository, EntidadBeneficiariaMapper mapper) {
    this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
    this.necesidadRepository = necesidadRepository;
    this.mapper = mapper;
  }

  @Override
  public List<EntidadBeneficiariaResponseDTO> findAll() {
    return entidadBeneficiariaRepository.findAll().stream().map(this.mapper::toResponse).toList();
  }

  @Override
  public EntidadBeneficiariaResponseDTO findById(Long id) {
    return this.mapper.toResponse(buscarPorId(id));
  }

  @Override
  public EntidadBeneficiariaResponseDTO create(EntidadBeneficiariaCreateRequestDTO request) {
    this.validateCreateRequest(request);
    EntidadBeneficiaria entidad = this.mapper.toEntity(request);
    entidadBeneficiariaRepository.save(entidad);
    return this.mapper.toResponse(entidad);
  }

  // Para evitar hacer dos metodos parecidos, tanto para borrar representantes o para agregarlos
  // decidimos que la lista de representantes de la entidad sea pisada por la nueva.
  @Override
  public EntidadBeneficiariaResponseDTO update(Long id, EntidadBeneficiariaUpdateRequestDTO request) {
    EntidadBeneficiaria entidad = this.buscarPorId(id);
    this.validateUpdateRequest(request);
    entidad.setRazonSocial(request.razonSocial());
    entidad.setDireccion(request.direccion());
    entidad.cambiarTelefono(request.telefono());
    this.actualizarRepresentantes(entidad, request.representantes());
    entidadBeneficiariaRepository.save(entidad);
    return this.mapper.toResponse(entidad);

  }

  @Override
  public void delete(Long id) {

    EntidadBeneficiaria entidad = this.buscarPorId(id);
    List<Necesidad> necesidades = necesidadRepository.findByEntidadBeneficiaria(entidad);
    if (!necesidades.isEmpty()) necesidadRepository.deleteAll(necesidades); // TODO: Ver si hay un mejor nombre para el método
    this.entidadBeneficiariaRepository.delete(entidad);

  }

  private EntidadBeneficiaria buscarPorId(Long id) {
    return this.entidadBeneficiariaRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("No se encontró a ninguna entidad beneficiaria con el ID: " + id));
  }

  private void validateCreateRequest(EntidadBeneficiariaCreateRequestDTO request) {
    if (request == null) throw new BusinessException("El cuerpo de la petición es obligatorio");
    if (request.razonSocial() == null || request.razonSocial().isBlank()) throw new BusinessException("La razón social es obligatoria");
    if (request.direccion() == null /*|| request.direccion().isBlank()*/) throw new BusinessException("La dirección es obligatoria"); // TODO: Agregar un DTO para la dirección.
    if (request.telefono() == null || request.telefono().isBlank()) throw new BusinessException("El teléfono es obligatorio");
    if (request.representantes() == null || request.representantes().isEmpty()) throw new BusinessException("Debe proporcionar al menos un representante");
  }

  private void validateUpdateRequest(EntidadBeneficiariaUpdateRequestDTO request) {
    if (request == null) throw new BusinessException("El cuerpo de la petición es obligatorio");
    if (request.razonSocial() == null || request.razonSocial().isBlank()) throw new BusinessException("La razón social es obligatoria");
    if (request.direccion() == null /*|| request.direccion().isBlank()*/) throw new BusinessException("La dirección es obligatoria"); // TODO: Agregar un DTO para la dirección.
    if (request.telefono() == null || request.telefono().isBlank()) throw new BusinessException("El teléfono es obligatorio");
    if (request.representantes() == null || request.representantes().isEmpty()) throw new BusinessException("Debe proporcionar al menos un representante");
  }

  private void actualizarRepresentantes(EntidadBeneficiaria entidad, List<RepresentanteDTO> representantes){
    List<Representante> nuevosRepresentantes = representantes.stream()
            .map(this.mapper::toEntity)
            .toList();
    entidad.reemplazarRepresentantes(nuevosRepresentantes);
  }
}