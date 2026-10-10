package ar.edu.utn.frba.ddsi.autenticacion.services.impl;

import ar.edu.utn.frba.ddsi.autenticacion.dto.usuario.UsuarioCreateRequest;
import ar.edu.utn.frba.ddsi.autenticacion.dto.usuario.UsuarioCreateResponse;
import ar.edu.utn.frba.ddsi.autenticacion.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.autenticacion.models.entities.Usuario;
import ar.edu.utn.frba.ddsi.autenticacion.models.repositories.UsuarioRepository;
import ar.edu.utn.frba.ddsi.autenticacion.services.UsuarioService;
import ar.edu.utn.frba.ddsi.autenticacion.utils.PasswordGeneratorUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {
  private final UsuarioRepository usuarioRepository;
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
  public UsuarioCreateResponse create(UsuarioCreateRequest request) { // Revisar si vale la pena implementar Mapper.
    this.checkIfExists(request);

    String contrasenia = this.passwordGeneratorUtil.generate();
    Usuario usuario = new Usuario(request.nombre(), this.passwordEncoder.encode(contrasenia), request.rol());
    Usuario guardado = this.usuarioRepository.save(usuario);

    return new UsuarioCreateResponse(guardado.getId(), guardado.getNombre(), contrasenia);
  }
}
