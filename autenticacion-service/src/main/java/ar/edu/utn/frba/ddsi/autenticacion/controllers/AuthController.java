package ar.edu.utn.frba.ddsi.autenticacion.controllers;

import ar.edu.utn.frba.ddsi.autenticacion.dto.AuthResponse;
import ar.edu.utn.frba.ddsi.autenticacion.dto.LoginRequest;
import ar.edu.utn.frba.ddsi.autenticacion.dto.RefreshRequest;
import ar.edu.utn.frba.ddsi.autenticacion.dto.TokenResponse;
import ar.edu.utn.frba.ddsi.autenticacion.models.entities.Usuario;
import ar.edu.utn.frba.ddsi.autenticacion.services.LoginService;
import ar.edu.utn.frba.ddsi.autenticacion.utils.JwtUtil;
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
  private final JwtUtil jwtUtil;

  /*
  @PostMapping
  public AuthResponse login(@Valid @RequestBody LoginRequest request) {
    Usuario usuario = this.loginService.authenticate(request);
    String accessToken = this.loginService.generateAccessToken(usuario);
    String refreshToken = this.loginService.generateRefreshToken(request.username());
  }

  @PostMapping("/refresh")
  public TokenResponse refresh(@Valid @RequestBody RefreshRequest request) {
    return this.loginService.refresh(request);
  }
  */
}
