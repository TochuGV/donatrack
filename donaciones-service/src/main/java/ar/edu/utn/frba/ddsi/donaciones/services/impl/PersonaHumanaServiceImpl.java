package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaUpdateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.mappers.PersonaHumanaMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaHumanaService;

import java.util.List;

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
    return this.mapper.toResponse(); // TODO: Crear un método privado para buscar por ID y lanzar error en caso de no encontrar.
  }

  @Override
  public PersonaHumanaResponseDTO create(PersonaHumanaCreateRequestDTO request) {
    PersonaHumana persona = this.mapper.toEntity(request);
    // TODO: Crear un método de validación de métodos únicos. Debería estar en el dominio?
    return this.mapper.toResponse(this.repository.save(persona));
  }

  @Override
  public PersonaHumanaResponseDTO update(Long id, PersonaHumanaUpdateRequestDTO request) {
    PersonaHumana persona;
    // TODO: Realizar todas las validaciones de la petición.
    // TODO: Crear un método para actualizar los contactos en caso de ser necesario.

    this.repository.save(persona);
    return this.mapper.toResponse(persona);
  }

  @Override
  public void delete(Long id){
    PersonaHumana persona;
    this.repository.delete(persona);
  }
}
