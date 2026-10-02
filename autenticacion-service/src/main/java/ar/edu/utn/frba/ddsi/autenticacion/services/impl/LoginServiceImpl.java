package ar.edu.utn.frba.ddsi.autenticacion.services.impl;

import ar.edu.utn.frba.ddsi.autenticacion.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.autenticacion.models.entities.Usuario;
import ar.edu.utn.frba.ddsi.autenticacion.models.repositories.UsuarioRepository;
import ar.edu.utn.frba.ddsi.autenticacion.services.LoginService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LoginServiceImpl implements LoginService {
  private final UsuarioRepository usuarioRepository;
  // private final UsuarioMapper usuarioMapper; // Revisar si tiene sentido crear uno.
  //private final JwtUtil jwtUtil; // Crear carpeta 'utils'.
  private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

  @Override
  public Usuario authenticate(String nombre, String contrasenia) {
    Usuario usuario = this.usuarioRepository.findByNombre(nombre)
      .orElseThrow(() -> new ResourceNotFoundException("Usuario")); // Revisar si es la excepción correcta.

    if (!this.passwordEncoder.matches(contrasenia, usuario.getContrasenia())) {
      throw new ResourceNotFoundException("Usuario"); // Revisar si es la excepción correcta.
    }

    return usuario;
  }

  @Override
  public String generateAccessToken(Usuario usuario) {
    return "0";
  }

  @Override
  public String generateRefreshToken(String nombre) {
    return "0";
  }

  @Override
  public String generateAccessTokenByName(String nombre) {
    return "0";
  }

  private Usuario buscarPorNombre(String nombre) {
    return this.usuarioRepository.findByNombre(nombre)
      .orElseThrow(() -> new ResourceNotFoundException("No se encontró a un usuario con nombre: " + nombre));
  }
}
