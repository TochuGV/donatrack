package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaCreateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaUpdateRequestDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaJuridicaService;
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
@RequestMapping("/personas-juridicas")
public class PersonaJuridicaController {
  private final PersonaJuridicaService personaJuridicaService;

  @GetMapping
  public List<PersonaJuridicaResponseDTO> getAll() {
    return this.personaJuridicaService.findAll();
  }

  @GetMapping("/{id}")
  public PersonaJuridicaResponseDTO getById(@PathVariable Long id) {
    return this.personaJuridicaService.findById(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public PersonaJuridicaResponseDTO create(@RequestBody PersonaJuridicaCreateRequestDTO request) {
    return this.personaJuridicaService.create(request);
  }

  @PutMapping("/{id}")
  public PersonaJuridicaResponseDTO update(@PathVariable Long id, @RequestBody PersonaJuridicaUpdateRequestDTO request) {
    return this.personaJuridicaService.update(id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    this.personaJuridicaService.delete(id);
  }
}