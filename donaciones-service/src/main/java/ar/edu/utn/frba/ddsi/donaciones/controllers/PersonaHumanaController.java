package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaUpdateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaHumanaService;
import lombok.RequiredArgsConstructor;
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
@RequiredArgsConstructor
@RequestMapping("/personas-humanas")
public class PersonaHumanaController {
  private final PersonaHumanaService personaHumanaService;

  @GetMapping
  public List<PersonaHumanaResponseDTO> getAll() {
    return this.personaHumanaService.findAll();
  }

  @GetMapping("/{id}")
  public PersonaHumanaResponseDTO getById(@PathVariable Long id) {
    return this.personaHumanaService.findById(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public PersonaHumanaResponseDTO create(@RequestBody PersonaHumanaCreateRequestDTO request) {
    return this.personaHumanaService.create(request);
  }

  @PutMapping("/{id}")
  public PersonaHumanaResponseDTO update(@PathVariable Long id, @RequestBody PersonaHumanaUpdateRequestDTO request) {
    return this.personaHumanaService.update(id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    this.personaHumanaService.delete(id);
  }
}