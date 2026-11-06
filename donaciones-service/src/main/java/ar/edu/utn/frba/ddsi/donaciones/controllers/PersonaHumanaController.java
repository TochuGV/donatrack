package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.DonanteActivacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaUpdateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.usuario.VinculoUsuarioRequest;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaHumanaService;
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
@RequestMapping("/personas-humanas")
public class PersonaHumanaController {
  private final PersonaHumanaService personaHumanaService;

  @GetMapping("/activacion")
  public DonanteActivacionResponse buscarParaActivacion(@RequestParam String contacto) {
    return this.personaHumanaService.buscarParaActivacion(contacto);
  }

  @GetMapping
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('GESTIONAR_DONANTES')")
  public List<PersonaHumanaResponse> getAll(@RequestParam(required = false) String q) {
    if (q != null && !q.isBlank()) {
      return this.personaHumanaService.buscar(q.trim());
    }
    return this.personaHumanaService.findAll();
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('EDITAR_PERFIL') and @authorizationUtil.esPersonaHumanaDelUsuario(#id)")
  public PersonaHumanaResponse getById(@PathVariable Long id) {
    return this.personaHumanaService.findById(id);
  }

  @GetMapping("/users/{id}")
  @PreAuthorize("hasRole('ADMIN') or #id == @authorizationUtil.usuarioActual()")
  public PersonaHumanaResponse getByUserId(@PathVariable Long id) {
    return this.personaHumanaService.findByUserId(id);
  }

  @PostMapping
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('GESTIONAR_DONANTES')")
  @ResponseStatus(HttpStatus.CREATED)
  public PersonaHumanaResponse create(@Valid @RequestBody PersonaHumanaCreateRequest request) {
    return this.personaHumanaService.create(request);
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN') or hasAnyAuthority('EDITAR_PERFIL') and @authorizationUtil.esPersonaHumanaDelUsuario(#id)")
  public PersonaHumanaResponse update(@PathVariable Long id, @Valid @RequestBody PersonaHumanaUpdateRequest request) {
    return this.personaHumanaService.update(id, request);
  }

  @PatchMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('EDITAR_PERFIL') and @authorizationUtil.esPersonaHumanaDelUsuario(#id)")
  public PersonaHumanaResponse updateUserId(@PathVariable Long id, @Valid @RequestBody VinculoUsuarioRequest request) {
    return this.personaHumanaService.vincularUsuario(id, request);
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('EDITAR_PERFIL') and @authorizationUtil.esPersonaHumanaDelUsuario(#id)")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    this.personaHumanaService.delete(id);
  }
}
