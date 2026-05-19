package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaUpdateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaHumanaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/donaciones-service/personas-humanas") // TODO: Se puede sacar '/donaciones-service' y configuarlo en 'application.properties' para no repetirlo en cada archivo. La línea sería 'server.servlet.context-path=/donaciones-service'.
public class PersonaHumanaController {
  private final PersonaHumanaService service;

  public PersonaHumanaController(PersonaHumanaService personaHumanaService) {
    this.service = personaHumanaService;
  }

  @GetMapping
  public List<PersonaHumanaResponseDTO> getAll() {
    return this.service.findAll();
  }

  @GetMapping("/{id}")
  public PersonaHumanaResponseDTO getById(@PathVariable Long id) {
    return this.service.findById(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public PersonaHumanaResponseDTO create(@RequestBody PersonaHumanaCreateRequestDTO request) {
    return this.service.create(request);
  }

  @PutMapping("/{id}")
  public PersonaHumanaResponseDTO update(@PathVariable Long id, @RequestBody PersonaHumanaUpdateRequestDTO request) {
    return this.service.update(id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    this.service.delete(id);
  }
}