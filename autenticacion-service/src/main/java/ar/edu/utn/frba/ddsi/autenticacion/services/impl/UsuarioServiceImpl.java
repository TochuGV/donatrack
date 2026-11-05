package ar.edu.utn.frba.ddsi.autenticacion.services.impl;

import ar.edu.utn.frba.ddsi.autenticacion.dto.usuario.UsuarioContraseniaUpdateRequest;
import ar.edu.utn.frba.ddsi.autenticacion.dto.usuario.UsuarioCreateRequest;
import ar.edu.utn.frba.ddsi.autenticacion.dto.usuario.UsuarioCreateResponse;
import ar.edu.utn.frba.ddsi.autenticacion.dto.usuario.UsuarioNombreUpdateRequest;
import ar.edu.utn.frba.ddsi.autenticacion.mappers.UsuarioMapper;
import ar.edu.utn.frba.ddsi.autenticacion.models.entities.Usuario;
import ar.edu.utn.frba.ddsi.autenticacion.models.repositories.UsuarioRepository;
import ar.edu.utn.frba.ddsi.autenticacion.services.UsuarioService;
import ar.edu.utn.frba.ddsi.autenticacion.utils.PasswordGeneratorUtil;
import ar.edu.utn.frba.ddsi.common.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.common.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.common.exceptions.UnauthorizedException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {
  private final UsuarioRepository usuarioRepository;
  private final UsuarioMapper usuarioMapper;
  private final PasswordGeneratorUtil passwordGeneratorUtil;
  private final PasswordEncoder passwordEncoder;

  @Override
  public void checkIfExists(UsuarioCreateRequest request) {
    if (this.usuarioRepository.existsByNombre(request.nombre())) {
      throw new ConflictException("Ya existe un usuario con el nombre: " + request.nombre());
    }
  }

  @Override
  @Transactional
  public UsuarioCreateResponse create(UsuarioCreateRequest request) {
    this.checkIfExists(request);
    String contrasenia = this.passwordGeneratorUtil.generate();
    Usuario usuario = this.usuarioMapper.toEntity(request, this.passwordEncoder.encode(contrasenia));
    Usuario nuevoUsuario = this.usuarioRepository.save(usuario);
    return this.usuarioMapper.toResponse(nuevoUsuario, contrasenia);
  }

  @Override
  @Transactional
  public void cambiarNombre(Long usuarioId, UsuarioNombreUpdateRequest request) {
    Usuario usuario = this.buscarPorId(usuarioId);

    if (!this.passwordEncoder.matches(request.contraseniaActual(), usuario.getContrasenia())) { // TODO: Crear método privado para reutilizar código.
      throw new UnauthorizedException("La contraseña actual es incorrecta");
    }

    if (this.usuarioRepository.existsByNombreAndIdNot(request.nombre(), usuarioId)) {
      throw new ConflictException("Ya existe un usuario con el nombre: " + request.nombre());
    }

    usuario.setNombre(request.nombre());
    this.usuarioRepository.save(usuario);
  }

  @Override
  @Transactional
  public void cambiarContrasenia(Long usuarioId, UsuarioContraseniaUpdateRequest request) {
    Usuario usuario = this.buscarPorId(usuarioId);

    if (!this.passwordEncoder.matches(request.contraseniaActual(), usuario.getContrasenia())) {
      throw new UnauthorizedException("La contraseña actual es incorrecta");
    }

    usuario.setContrasenia(this.passwordEncoder.encode(request.contraseniaNueva()));
    this.usuarioRepository.save(usuario);
  }

  private Usuario buscarPorId(Long usuarioId) {
    return this.usuarioRepository.findById(usuarioId)
      .orElseThrow(() -> new ResourceNotFoundException("No se encontró al usuario con ID: " + usuarioId));
  }
}
