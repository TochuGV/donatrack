package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaUpdateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.usuario.VinculoUsuarioRequest;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaJuridicaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/personas-juridicas")
public class PersonaJuridicaController {
  private final PersonaJuridicaService personaJuridicaService;

  @GetMapping
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('GESTIONAR_DONANTES')")
  public List<PersonaJuridicaResponse> getAll(@RequestParam(required = false) String q) {
    if (q != null && !q.isBlank()) {
      return this.personaJuridicaService.buscar(q.trim());
    }
    return this.personaJuridicaService.findAll();
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAnyAuthority('EDITAR_PERFIL', 'GESTIONAR_DONANTES')")
  public PersonaJuridicaResponse getById(@PathVariable Long id) {
    return this.personaJuridicaService.findById(id);
  }

  @PostMapping
  @PreAuthorize("hasRole('ADMIN') and hasAuthority('GESTIONAR_DONANTES')")
  @ResponseStatus(HttpStatus.CREATED)
  public PersonaJuridicaResponse create(@Valid  @RequestBody PersonaJuridicaCreateRequest request) {
    return this.personaJuridicaService.create(request);
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasAnyAuthority('EDITAR_PERFIL', 'GESTIONAR_DONANTES')")
  public PersonaJuridicaResponse update(@PathVariable Long id, @Valid @RequestBody PersonaJuridicaUpdateRequest request) {
    return this.personaJuridicaService.update(id, request);
  }

  @PatchMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN') and hasAuthority('GESTIONAR_USUARIOS')")
  public PersonaJuridicaResponse updateUserId(@PathVariable Long id, @Valid @RequestBody VinculoUsuarioRequest request) {
    return this.personaJuridicaService.vincularUsuario(id, request);
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN') and hasAuthority('GESTIONAR_DONANTES')")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    this.personaJuridicaService.delete(id);
  }
}