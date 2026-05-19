package ar.edu.utn.frba.ddsi.donaciones.services.impl;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.*;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaUpdateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaUpdateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.mappers.PersonaDonanteMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.*;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaDonanteRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaDonanteService;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class PersonaDonanteServiceImpl implements PersonaDonanteService {
  private final PersonaDonanteRepository repository;
  private final PersonaDonanteMapper mapper;

  public PersonaDonanteServiceImpl(PersonaDonanteRepository repository, PersonaDonanteMapper personaDonanteMapper) {
    this.repository = repository;
    this.mapper = personaDonanteMapper;
  }

  @Override
  public List<DonanteResponseDTO> obtenerTodos() {
    return this.repository.findAll().stream().map(this.mapper::toResponse).toList();
  }

  @Override
  public DonanteResponseDTO obtenerPorId(Long id) {
    return this.mapper.toResponse(buscarPorId(id));
  }

  // Averiguar si existe alguna forma de modularizar estos dos métodos siguientes.

  @Override
  public DonanteResponseDTO crear(PersonaHumanaCreateRequestDTO request) {
    PersonaHumana humana = this.mapper.toEntity(request);
    validarContactosUnicos(humana.getListaMediosContacto(), null); // ???
    return this.mapper.toResponse(this.repository.save(humana));
  }

  @Override
  public DonanteResponseDTO crear(PersonaJuridicaCreateRequestDTO request) {
    PersonaJuridica juridica = this.mapper.toEntity(request);
    validarContactosUnicos(juridica.getListaMediosContacto(), null); // ???
    return this.mapper.toResponse(this.repository.save(juridica));
  }

  @Override
  public DonanteResponseDTO crear(DonanteImportDTO request) {
    PersonaDonante donante = this.mapper.toEntity(request);
    validarContactosUnicos(donante.getListaMediosContacto(), null); // ???
    return this.mapper.toResponse(this.repository.save(donante));
  }

  @Override
  public DonanteResponseDTO actualizarPorId(Long id, PersonaHumanaUpdateRequestDTO request) {
    PersonaDonante donante = buscarPorId(id);

    if (!(donante instanceof PersonaHumana humana)) {
      throw new IllegalArgumentException("El donante con ID " + id + " no es una persona humana.");
    }

    if (request.nombre() != null) humana.setNombre(request.nombre());
    if (request.apellido() != null) humana.setApellido(request.apellido());

    actualizarContactos(humana, request.contactos(), id);

    this.repository.save(donante);
    return this.mapper.toResponse(donante);
  }

  @Override
  public DonanteResponseDTO actualizarPorId(Long id, PersonaJuridicaUpdateRequestDTO request) {
    PersonaDonante donante = buscarPorId(id);

    if (!(donante instanceof PersonaJuridica juridica)) {
      throw new IllegalArgumentException("El donante con ID " + id + " no es una persona jurídica.");
    }

    if (request.razonSocial() != null) juridica.setRazonSocial(request.razonSocial());

    actualizarContactos(juridica, request.contactos(), id);

    this.repository.save(donante);
    return this.mapper.toResponse(donante);
  }

  @Override
  public void eliminarPorId(Long id) {
    PersonaDonante donante = buscarPorId(id);
    this.repository.delete(donante);
  }

  @Override
  public void procesarDonanteImportado(DonanteImportDTO donanteDTO) {

    String email = donanteDTO.contactos().stream()
            .filter(c -> c.tipo().equalsIgnoreCase("CORREO"))
            .map(MedioContactoDTO::valor)
            .findFirst()
            .orElse(null);

    if (email == null) {
      throw new IllegalArgumentException("El donante a importar no tiene un correo válido.");
    }

    Optional<PersonaDonante> donanteExistente = this.repository.findByMedioContacto(email);

    if (donanteExistente.isPresent()) {
      Long id = donanteExistente.get().getId();
      if (donanteDTO.tipoPersona().equals("HUMANA")) {
        this.actualizarPorId(id, this.mapper.toHumanaUpdateDTO(donanteDTO));
      } else if (donanteDTO.tipoPersona().equals("JURIDICA")) {
        this.actualizarPorId(id, this.mapper.toJuridicaUpdateDTO(donanteDTO));
      } else {
        throw new IllegalArgumentException("Tipo de persona no reconocido: " + donanteDTO.tipoPersona());
      }
    } else {
      this.crear(donanteDTO);
    }
  }

  private PersonaDonante buscarPorId(Long id) {
    return this.repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("No se encontró a ningún donante con el ID: " + id));
  }

  private void validarContactosUnicos(List<MedioContacto> contactos, Long id) {
    contactos.forEach(medio -> {
      this.repository.findByMedioContacto(medio.getValor()).ifPresent(donanteExistente -> {
        if (!donanteExistente.getId().equals(id)) {
          throw new IllegalArgumentException("El medio de contacto '" + medio.getValor() + "' ya se encuentra registrado por otro donante");
        }
      });
    });
  }

  private void actualizarContactos(PersonaDonante donante, List<MedioContactoDTO> contactos, Long id) {
    if (contactos != null && !contactos.isEmpty()) {
      MedioContacto[] nuevosContactos = this.mapper.parsearMediosContacto(contactos);
      validarContactosUnicos(Arrays.asList(nuevosContactos), id);
      donante.reemplazarMediosContacto(nuevosContactos);
    }
  }
}