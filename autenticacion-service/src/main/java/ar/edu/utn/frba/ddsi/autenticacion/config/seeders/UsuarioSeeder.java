package ar.edu.utn.frba.ddsi.autenticacion.config.seeders;

import ar.edu.utn.frba.ddsi.autenticacion.models.entities.Rol;
import ar.edu.utn.frba.ddsi.autenticacion.models.entities.Usuario;
import ar.edu.utn.frba.ddsi.autenticacion.models.repositories.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UsuarioSeeder implements ApplicationRunner {
  private final UsuarioRepository usuarioRepository;
  private final PasswordEncoder passwordEncoder;

  @Override
  public void run(ApplicationArguments args) {
    if (this.usuarioRepository.existsByNombre("admin")) return;
    this.usuarioRepository.save(new Usuario("admin", this.passwordEncoder.encode("abc"), Rol.ADMIN));
    this.usuarioRepository.save(new Usuario("ph1", this.passwordEncoder.encode("123"), Rol.DONANTE));
    this.usuarioRepository.save(new Usuario("ph2", this.passwordEncoder.encode("123"), Rol.DONANTE));
    this.usuarioRepository.save(new Usuario("ph3", this.passwordEncoder.encode("123"), Rol.DONANTE));
    this.usuarioRepository.save(new Usuario("ph4", this.passwordEncoder.encode("123"), Rol.DONANTE));
    this.usuarioRepository.save(new Usuario("ph5", this.passwordEncoder.encode("123"), Rol.DONANTE));
    this.usuarioRepository.save(new Usuario("pj1", this.passwordEncoder.encode("456"), Rol.DONANTE));
    this.usuarioRepository.save(new Usuario("pj2", this.passwordEncoder.encode("456"), Rol.DONANTE));
    this.usuarioRepository.save(new Usuario("pj3", this.passwordEncoder.encode("456"), Rol.DONANTE));
    this.usuarioRepository.save(new Usuario("pj4", this.passwordEncoder.encode("456"), Rol.DONANTE));
    this.usuarioRepository.save(new Usuario("pj5", this.passwordEncoder.encode("456"), Rol.DONANTE));
    this.usuarioRepository.save(new Usuario("eb1", this.passwordEncoder.encode("789"), Rol.ENTIDAD_BENEFICIARIA));
    this.usuarioRepository.save(new Usuario("eb2", this.passwordEncoder.encode("789"), Rol.ENTIDAD_BENEFICIARIA));
    this.usuarioRepository.save(new Usuario("eb3", this.passwordEncoder.encode("789"), Rol.ENTIDAD_BENEFICIARIA));
    this.usuarioRepository.save(new Usuario("eb4", this.passwordEncoder.encode("789"), Rol.ENTIDAD_BENEFICIARIA));
    this.usuarioRepository.save(new Usuario("eb5", this.passwordEncoder.encode("789"), Rol.ENTIDAD_BENEFICIARIA));
  }
}
