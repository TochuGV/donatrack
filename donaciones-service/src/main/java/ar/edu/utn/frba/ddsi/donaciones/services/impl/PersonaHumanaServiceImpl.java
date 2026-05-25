package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.MedioContactoHumanoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaUpdateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.PersonaHumanaMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaHumanaService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PersonaHumanaServiceImpl implements PersonaHumanaService {
  private final PersonaHumanaRepository repository;
  private final PersonaHumanaMapper mapper;

  public PersonaHumanaServiceImpl(PersonaHumanaRepository repository, PersonaHumanaMapper mapper) {
    this.repository = repository;
    this.mapper = mapper;
  }

  @Override
  public List<PersonaHumanaResponseDTO> findAll() {
    return this.repository.findAll().stream().map(this.mapper::toResponse).toList();
  }

  @Override
  public PersonaHumanaResponseDTO findById(Long id) {
    return this.mapper.toResponse(this.buscarPorId(id));
  }

  @Override
  public PersonaHumanaResponseDTO create(PersonaHumanaCreateRequestDTO request) {
    this.validateCreateRequest(request);
    PersonaHumana persona = this.mapper.toEntity(request);
    this.validarContactosUnicos(persona.obtenerMediosContacto(), null);
    return this.mapper.toResponse(this.repository.save(persona));
  }

  @Override
  public PersonaHumanaResponseDTO update(Long id, PersonaHumanaUpdateRequestDTO request) {
    PersonaHumana persona = this.buscarPorId(id);
    this.validateUpdateRequest(request);
    persona.setNombre(request.nombre());
    persona.setApellido(request.apellido());
    this.actualizarContactos(persona, request.contactos(), id);
    this.repository.save(persona);
    return this.mapper.toResponse(persona);
  }

  @Override
  public void procesarDonanteImportado(PersonaHumanaCreateRequestDTO request) { // FIXME: Revisar si es mejor crear un DTO separado o utilizar el de creación.
    String email = request.contactos().stream()
            .filter(c -> c.tipo().equalsIgnoreCase("CORREO"))
            .map(MedioContactoHumanoDTO::valor)
            .findFirst()
            .orElse(null);

    if (email == null) throw new IllegalArgumentException("El donante a importar no tiene un correo válido.");

    Optional<PersonaHumana> donanteExistente = this.repository.findByMedioContacto(email);

    if (donanteExistente.isPresent()) {
      PersonaHumana persona = donanteExistente.get();

      if (request.nombre() != null) persona.setNombre(request.nombre());
      if (request.apellido() != null) persona.setApellido(request.apellido());

      this.actualizarContactos(persona, request.contactos(), persona.getId());
      this.repository.save(persona);
    } else {
      this.create(request);
    }
  }

  @Override
  public void delete(Long id){
    PersonaHumana persona = this.buscarPorId(id);
    this.repository.delete(persona);
  }

  private PersonaHumana buscarPorId(Long id) {
    return this.repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("No se encontró a ninguna persona humana con el ID: " + id));
  }


  private void validateCreateRequest(PersonaHumanaCreateRequestDTO request) {
    if (request == null) throw new BusinessException("El cuerpo de la petición es obligatorio");
    if (request.nombre() == null || request.nombre().isBlank()) throw new BusinessException("El nombre es obligatorio");
    if (request.apellido() == null || request.apellido().isBlank()) throw new BusinessException("El apellido es obligatorio");
    if (request.documento() == null) throw new BusinessException("El documento (DNI) es obligatorio.");
    if (request.contactos() == null || request.contactos().isEmpty()) throw new BusinessException("Debe proporcionar al menos un medio de contacto.");
  }

  private void validateUpdateRequest(PersonaHumanaUpdateRequestDTO request) {
    if (request == null) throw new BusinessException("El cuerpo de la petición es obligatorio");
    if (request.nombre() == null || request.nombre().isBlank()) throw new BusinessException("El nombre es obligatorio");
    if (request.apellido() == null || request.apellido().isBlank()) throw new BusinessException("El apellido es obligatorio");
    if (request.contactos() == null || request.contactos().isEmpty()) throw new BusinessException("Debe proporcionar al menos un medio de contacto.");
  }

  private void validateCreateRequest(PersonaHumanaCreateRequestDTO request) {
    if (request == null) throw new BusinessException("El cuerpo de la petición es obligatorio");
    if (request.nombre() == null || request.nombre().isBlank()) throw new BusinessException("El nombre es obligatorio");
    if (request.apellido() == null || request.apellido().isBlank()) throw new BusinessException("El apellido es obligatorio");
    if (request.documento() == null) throw new BusinessException("El documento (DNI) es obligatorio.");
    if (request.contactos() == null || request.contactos().isEmpty()) throw new BusinessException("Debe proporcionar al menos un medio de contacto.");
  }

  private void validateUpdateRequest(PersonaHumanaUpdateRequestDTO request) {
    if (request == null) throw new BusinessException("El cuerpo de la petición es obligatorio");
    if (request.nombre() == null || request.nombre().isBlank()) throw new BusinessException("El nombre es obligatorio");
    if (request.apellido() == null || request.apellido().isBlank()) throw new BusinessException("El apellido es obligatorio");
    if (request.contactos() == null || request.contactos().isEmpty()) throw new BusinessException("Debe proporcionar al menos un medio de contacto.");
  }

  private void validarContactosUnicos(List<MedioContacto> contactos, Long id) {
    contactos.forEach(medio -> {
      this.repository.findByMedioContacto(medio.getValor()).ifPresent(donanteExistente -> {
        if (!donanteExistente.getId().equals(id)) {
          throw new ConflictException("El medio de contacto '" + medio.getValor() + "' ya se encuentra registrado.");
        }
      });
    });
  }

  private void actualizarContactos(PersonaHumana persona, List<MedioContactoHumanoDTO> contactosDTO, Long id) {
    if (contactosDTO != null && !contactosDTO.isEmpty()) {
      List<MedioContacto> nuevosContactos = this.mapper.toMediosContacto(contactosDTO);
      this.validarContactosUnicos(nuevosContactos, id);
      persona.reemplazarMediosContacto(nuevosContactos);
    }
  }
}
