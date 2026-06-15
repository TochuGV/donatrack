package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.clients.IncentivosRestClient;
import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.ReferenciaExternaRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.MedioContactoHumanoDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaUpdateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.PersonaHumanaMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.publishers.DonacionesEventPublisher;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaHumanaService;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class PersonaHumanaServiceImpl implements PersonaHumanaService {
  private final PersonaHumanaRepository repository;
  private final DonacionRepository donacionRepository;
  private final PersonaHumanaMapper mapper;
  private final DonacionesEventPublisher publisher;
  private final IncentivosRestClient client;

  public PersonaHumanaServiceImpl(PersonaHumanaRepository repository, DonacionRepository donacionRepository, PersonaHumanaMapper mapper, DonacionesEventPublisher publisher, IncentivosRestClient client) {
    this.repository = repository;
    this.donacionRepository = donacionRepository;
    this.mapper = mapper;
    this.publisher = publisher;
    this.client = client;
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
    PersonaHumanaResponseDTO responseHumana = this.mapper.toResponse(this.repository.save(persona));
    System.out.println("ID A ENVIAR DE DONANTE HUMANO :" + responseHumana.id().toString());
    //client.enviarDonante(new ReferenciaExternaRequestDTO(responseHumana.id(), "HUMANA"));
    return responseHumana;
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
  @Override
  public void notificarDonantesInactivos() {
    FiltrosDonacion filtroUltimos20Dias = new FiltrosDonacion();
    filtroUltimos20Dias.setDesde(LocalDate.now().minusDays(20));
    this.repository.findAll().stream()
        .filter(donante -> {
          filtroUltimos20Dias.setIdDonante(donante.getId());
          return this.donacionRepository.getAllFiltered(filtroUltimos20Dias).isEmpty();
        })
        .forEach(donante -> this.publisher.publicarNotificacionUsuarioInactivo(donante));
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
