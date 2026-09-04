package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.clients.GeoCodingClient;
import ar.edu.utn.frba.ddsi.donaciones.clients.IncentivosRestClient;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.UbicacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaUpdateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.PersonaJuridicaMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaJuridicaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaJuridicaService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PersonaJuridicaServiceImpl implements PersonaJuridicaService {
  private final PersonaJuridicaRepository repository;
  private final PersonaJuridicaMapper mapper;
  private final IncentivosRestClient client;
  private final GeoCodingClient clienteUbicacion;

  public PersonaJuridicaServiceImpl(PersonaJuridicaRepository repository, PersonaJuridicaMapper mapper, IncentivosRestClient client, GeoCodingClient clienteUbicacion) {
    this.repository = repository;
    this.mapper = mapper;
    this.client = client;
    this.clienteUbicacion = clienteUbicacion;
  }

  @Override
  public List<PersonaJuridicaResponseDTO> findAll() {
    return this.repository.findAll().stream().map(this.mapper::toResponse).toList();
  }

  @Override
  public PersonaJuridicaResponseDTO findById(Long id) {
    return this.mapper.toResponse(this.buscarPorId(id));
  }

  @Override
  public PersonaJuridicaResponseDTO create(PersonaJuridicaCreateRequestDTO request) {
    this.validateCreateRequest(request);
    UbicacionDTO ubicacionDTO = clienteUbicacion.obtenerCoordenadas(request.direccion());
    if (ubicacionDTO == null)
      throw new BusinessException("No se pudo determinar la ubicación geográfica para la dirección indicada");
    PersonaJuridica persona = this.mapper.toEntity(request, ubicacionDTO);
    this.validarContactosUnicos(persona.obtenerMediosContacto(), null);
    PersonaJuridicaResponseDTO responseJuridica = this.mapper.toResponse(this.repository.save(persona));
    client.enviarDonante(this.mapper.toDTO(persona));
    return responseJuridica;
  }

  @Override
  public PersonaJuridicaResponseDTO update(Long id, PersonaJuridicaUpdateRequestDTO request) {
    PersonaJuridica persona = this.buscarPorId(id);
    this.validateUpdateRequest(request);
    persona.setRazonSocial(request.razonSocial());
    this.actualizarContactos(persona, request.contactos(), id);
    this.repository.save(persona);
    return this.mapper.toResponse(persona);
  } // TODO: Ver si es necesario un método 'reemplazarContactos'
  @Override
  public PersonaJuridicaResponseDTO procesarDonanteImportado(PersonaJuridicaCreateRequestDTO request) { // FIXME: Revisar si es mejor crear un DTO separado o utilizar el de creación.
    String email = request.contactos().stream()
            .filter(c -> c.tipo().equalsIgnoreCase("CORREO"))
            .map(MedioContactoDTO::valor)
            .findFirst()
            .orElse(null);

    if (email == null || email.isBlank()) throw new BusinessException("El donante a importar no tiene un correo válido.");

    Optional<PersonaJuridica> donanteExistente = this.repository.findByMedioContacto(email);

    if (donanteExistente.isPresent()) {
      PersonaJuridica persona = donanteExistente.get();
      if (request.razonSocial() != null) persona.setRazonSocial(request.razonSocial());
      this.actualizarContactos(persona, request.contactos(), persona.getId());
      return this.mapper.toResponse(this.repository.save(persona));
    } else {
      return this.create(request);
    }
  }

  @Override
  public void delete(Long id){
    PersonaJuridica persona = this.buscarPorId(id);
    this.repository.delete(persona);
  }

  private PersonaJuridica buscarPorId(Long id) {
    return this.repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("No se encontró a ninguna persona juridica con el ID: " + id));
  }

  private void validateCreateRequest(PersonaJuridicaCreateRequestDTO request) {
    if (request == null) throw new BusinessException("El cuerpo de la petición es obligatorio");
    if (request.razonSocial() == null || request.razonSocial().isBlank()) throw new BusinessException("La razón social es obligatoria");
    if (request.documento() == null) throw new BusinessException("El documento (CUIT) es obligatorio.");
    if (request.contactos() == null || request.contactos().isEmpty()) throw new BusinessException("Debe proporcionar al menos un medio de contacto.");
  }

  private void validateUpdateRequest(PersonaJuridicaUpdateRequestDTO request) {
    if (request == null) throw new BusinessException("El cuerpo de la petición es obligatorio");
    if (request.razonSocial() == null || request.razonSocial().isBlank()) throw new BusinessException("La razón social es obligatoria");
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

  private void actualizarContactos(PersonaJuridica persona, List<MedioContactoDTO> contactosDTO, Long id) {
    if (contactosDTO != null && !contactosDTO.isEmpty()) {
      List<MedioContacto> nuevosContactos = this.mapper.toEntityContactos(contactosDTO);
      this.validarContactosUnicos(nuevosContactos, id);
      persona.reemplazarMediosContacto(nuevosContactos);
    }
  }
}