package ar.edu.utn.frba.ddsi.autenticacion.controllers;

import ar.edu.utn.frba.ddsi.autenticacion.dto.usuario.UsuarioContraseniaUpdateRequest;
import ar.edu.utn.frba.ddsi.autenticacion.dto.usuario.UsuarioCreateRequest;
import ar.edu.utn.frba.ddsi.autenticacion.dto.usuario.UsuarioCreateResponse;
import ar.edu.utn.frba.ddsi.autenticacion.dto.usuario.UsuarioNombreUpdateRequest;
import ar.edu.utn.frba.ddsi.autenticacion.dto.usuario.UsuarioNombreUpdateResponse;
import ar.edu.utn.frba.ddsi.autenticacion.services.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/usuarios")
public class UsuarioController {
  private final UsuarioService usuarioService;

  @PostMapping("/validaciones")
  @PreAuthorize("hasRole('ADMIN') and hasAuthority('GESTIONAR_USUARIOS')")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void checkIfExists(@Valid @RequestBody UsuarioCreateRequest request) {
    this.usuarioService.checkIfExists(request);
  }

  @PostMapping
  @PreAuthorize("hasRole('ADMIN') and hasAuthority('GESTIONAR_USUARIOS')")
  @ResponseStatus(HttpStatus.CREATED)
  public UsuarioCreateResponse create(@Valid @RequestBody UsuarioCreateRequest request) {
    return this.usuarioService.create(request);
  }

  @PatchMapping("/me/nombre")
  @PreAuthorize("hasAuthority('EDITAR_PERFIL')")
  public UsuarioNombreUpdateResponse cambiarNombre(@Valid @RequestBody UsuarioNombreUpdateRequest request, Authentication authentication) {
    Long usuarioId = (Long) authentication.getDetails();
    return this.usuarioService.cambiarNombre(usuarioId, request);
  }

  @PatchMapping("/me/contrasenia")
  @PreAuthorize("hasAuthority('EDITAR_PERFIL')")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void cambiarContrasenia(@Valid @RequestBody UsuarioContraseniaUpdateRequest request, Authentication authentication) {
    Long usuarioId = (Long) authentication.getDetails();
    this.usuarioService.cambiarContrasenia(usuarioId, request);
  }
}
