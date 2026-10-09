package ar.edu.utn.frba.ddsi.autenticacion.services.impl;

import ar.edu.utn.frba.ddsi.autenticacion.dto.auth.AuthResponse;
import ar.edu.utn.frba.ddsi.autenticacion.dto.auth.LoginRequest;
import ar.edu.utn.frba.ddsi.autenticacion.dto.auth.RefreshRequest;
import ar.edu.utn.frba.ddsi.autenticacion.exceptions.UnauthorizedException;
import ar.edu.utn.frba.ddsi.autenticacion.models.entities.Usuario;
import ar.edu.utn.frba.ddsi.autenticacion.models.repositories.UsuarioRepository;
import ar.edu.utn.frba.ddsi.autenticacion.services.LoginService;
import ar.edu.utn.frba.ddsi.autenticacion.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LoginServiceImpl implements LoginService {
  private final UsuarioRepository usuarioRepository;
  private final JwtUtil jwtUtil;
  private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

  @Override
  public AuthResponse authenticate(LoginRequest request) {
    Usuario usuario = this.usuarioRepository.findByNombre(request.username())
      .orElseThrow(() -> new UnauthorizedException("Credenciales inválidas"));

    if (!this.passwordEncoder.matches(request.password(), usuario.getContrasenia())) {
      throw new UnauthorizedException("Credenciales inválidas");
    }

    String accessToken = this.jwtUtil.generateAccessToken(usuario);
    String refreshToken = this.jwtUtil.generateRefreshToken(usuario.getNombre());
    return new AuthResponse(accessToken, refreshToken);
  }

  @Override
  public AuthResponse refresh(RefreshRequest request) {
    Claims claims = this.parseRefreshToken(request.refreshToken());

    Usuario usuario = this.usuarioRepository.findByNombre(claims.getSubject())
      .orElseThrow(() -> new UnauthorizedException("Refresh token inválido"));

    String accessToken = this.jwtUtil.generateAccessToken(usuario);
    return new AuthResponse(accessToken, request.refreshToken());
  }

  private Claims parseRefreshToken(String token) {
    Claims claims;
    try {
      claims = this.jwtUtil.parseClaims(token);
    } catch (JwtException | IllegalArgumentException e) {
      throw new UnauthorizedException("Refresh Token inválido o vencido");
    }

    if (!JwtUtil.TYPE_REFRESH.equals(claims.get(JwtUtil.CLAIM_TYPE))) {
      throw new UnauthorizedException("El token provisto no es un refresh token");
    }
    return claims;
  }
}
