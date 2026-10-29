package ar.edu.utn.frba.ddsi.autenticacion.services.impl;

import ar.edu.utn.frba.ddsi.autenticacion.dto.usuario.UsuarioCreateRequest;
import ar.edu.utn.frba.ddsi.autenticacion.dto.usuario.UsuarioCreateResponse;
import ar.edu.utn.frba.ddsi.autenticacion.mappers.UsuarioMapper;
import ar.edu.utn.frba.ddsi.autenticacion.models.entities.Usuario;
import ar.edu.utn.frba.ddsi.autenticacion.models.repositories.UsuarioRepository;
import ar.edu.utn.frba.ddsi.autenticacion.services.UsuarioService;
import ar.edu.utn.frba.ddsi.autenticacion.utils.PasswordGeneratorUtil;
import ar.edu.utn.frba.ddsi.common.exceptions.ConflictException;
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
}
