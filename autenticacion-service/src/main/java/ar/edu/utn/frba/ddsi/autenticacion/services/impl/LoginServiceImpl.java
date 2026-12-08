package ar.edu.utn.frba.ddsi.autenticacion.services.impl;

import ar.edu.utn.frba.ddsi.autenticacion.dto.auth.AuthResponse;
import ar.edu.utn.frba.ddsi.autenticacion.dto.auth.LoginRequest;
import ar.edu.utn.frba.ddsi.autenticacion.dto.auth.RefreshRequest;
import ar.edu.utn.frba.ddsi.autenticacion.models.entities.Usuario;
import ar.edu.utn.frba.ddsi.autenticacion.models.repositories.UsuarioRepository;
import ar.edu.utn.frba.ddsi.autenticacion.services.LoginService;
import ar.edu.utn.frba.ddsi.autenticacion.utils.JwtUtil;
import ar.edu.utn.frba.ddsi.common.exceptions.UnauthorizedException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class LoginServiceImpl implements LoginService {
  private final UsuarioRepository usuarioRepository;
  private final JwtUtil jwtUtil;
  private final PasswordEncoder passwordEncoder;
  private final MeterRegistry meterRegistry;

  @Override
  public AuthResponse authenticate(LoginRequest request) {
    Usuario usuario = this.usuarioRepository.findByNombre(request.username())
      .orElseThrow(() -> {
        this.meterRegistry.counter("donatrack.auth.logins", "resultado", "fallido").increment();
        log.warn("Inicio de sesión fallido | username={} motivo=usuario_inexistente", request.username());
        return new UnauthorizedException("Credenciales inválidas");
      });

    if (!this.passwordEncoder.matches(request.password(), usuario.getContrasenia())) {
      this.meterRegistry.counter("donatrack.auth.logins", "resultado", "fallido").increment();
      log.warn("Inicio de sesión fallido | username={} motivo=credenciales_invalidas", request.username());
      throw new UnauthorizedException("Credenciales inválidas");
    }

    String accessToken = this.jwtUtil.generateAccessToken(usuario);
    String refreshToken = this.jwtUtil.generateRefreshToken(usuario.getNombre());
    this.meterRegistry.counter("donatrack.auth.logins", "resultado", "exitoso").increment();
    log.info("Inicio de sesión exitoso | usuarioId={} username={} rol={}",
      usuario.getId(), usuario.getNombre(), usuario.getRol());
    return new AuthResponse(accessToken, refreshToken);
  }

  @Override
  public AuthResponse refresh(RefreshRequest request) {
    Claims claims = this.parseRefreshToken(request.refreshToken());

    Usuario usuario = this.usuarioRepository.findByNombre(claims.getSubject())
      .orElseThrow(() -> {
        log.warn("Refresco de token fallido | username={} motivo=usuario_inexistente", claims.getSubject());
        return new UnauthorizedException("Refresh token inválido");
      });

    String accessToken = this.jwtUtil.generateAccessToken(usuario);
    log.debug("Token de acceso refrescado | usuarioId={} username={}", usuario.getId(), usuario.getNombre());
    return new AuthResponse(accessToken, request.refreshToken());
  }

  private Claims parseRefreshToken(String token) {
    Claims claims;
    try {
      claims = this.jwtUtil.parseClaims(token);
    } catch (JwtException | IllegalArgumentException e) {
      log.warn("Refresco de token fallido | motivo=token_invalido_o_vencido");
      throw new UnauthorizedException("Refresh Token inválido o vencido");
    }

    if (!JwtUtil.TYPE_REFRESH.equals(claims.get(JwtUtil.CLAIM_TYPE))) {
      log.warn("Refresco de token fallido | username={} motivo=tipo_token_invalido", claims.getSubject());
      throw new UnauthorizedException("El token provisto no es un refresh token");
    }
    return claims;
  }
}
