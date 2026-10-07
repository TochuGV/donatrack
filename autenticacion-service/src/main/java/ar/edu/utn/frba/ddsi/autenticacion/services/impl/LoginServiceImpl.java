package ar.edu.utn.frba.ddsi.autenticacion.services.impl;

import ar.edu.utn.frba.ddsi.autenticacion.dto.AuthResponse;
import ar.edu.utn.frba.ddsi.autenticacion.dto.LoginRequest;
import ar.edu.utn.frba.ddsi.autenticacion.dto.RefreshRequest;
import ar.edu.utn.frba.ddsi.autenticacion.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.autenticacion.exceptions.UnauthorizedException;
import ar.edu.utn.frba.ddsi.autenticacion.models.entities.Usuario;
import ar.edu.utn.frba.ddsi.autenticacion.models.repositories.UsuarioRepository;
import ar.edu.utn.frba.ddsi.autenticacion.services.LoginService;
import ar.edu.utn.frba.ddsi.autenticacion.utils.JwtUtil;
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
    String nombre = this.jwtUtil.validateToken(request.refreshToken());
    Usuario usuario = this.usuarioRepository.findByNombre(nombre)
      .orElseThrow(() -> new ResourceNotFoundException("No se encontró a un usuario con nombre: " + nombre));

    String accessToken = this.jwtUtil.generateAccessToken(usuario);
    return new AuthResponse(accessToken, request.refreshToken());
  }

  private Usuario buscarPorNombre(String nombre) {
    return this.usuarioRepository.findByNombre(nombre)
      .orElseThrow(() -> new ResourceNotFoundException("No se encontró a un usuario con nombre: " + nombre));
  }
}
