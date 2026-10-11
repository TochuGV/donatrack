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
    this.usuarioRepository.save(new Usuario("admin", this.passwordEncoder.encode("admin1234"), Rol.ADMIN));
  }
}
