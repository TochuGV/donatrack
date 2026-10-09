package ar.edu.utn.frba.ddsi.autenticacion.controllers;

import ar.edu.utn.frba.ddsi.autenticacion.dto.auth.AuthResponse;
import ar.edu.utn.frba.ddsi.autenticacion.dto.auth.LoginRequest;
import ar.edu.utn.frba.ddsi.autenticacion.dto.auth.RefreshRequest;
import ar.edu.utn.frba.ddsi.autenticacion.services.LoginService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {
  private final LoginService loginService;

  @PostMapping
  public AuthResponse login(@Valid @RequestBody LoginRequest request) {
    return this.loginService.authenticate(request);
  }

  @PostMapping("/refresh")
  public AuthResponse refresh(@Valid @RequestBody RefreshRequest request) {
    return this.loginService.refresh(request);
  }
}
