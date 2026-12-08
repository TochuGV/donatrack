package ar.edu.utn.frba.ddsi.notificaciones.config.seeders;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.DestinatarioId;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.TipoDestinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.DestinatarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class AdministradorDestinatarioSeeder implements ApplicationRunner {
  private final DestinatarioRepository destinatarioRepository;

  @Value("${donatrack.admin.notificacion.id:1}")
  private Long adminId;

  @Value("${donatrack.admin.notificacion.alias:Administrador}")
  private String adminAlias;

  @Value("${donatrack.admin.notificacion.email:walterhugoelperro@gmail.com}")
  private String adminEmail;

  @Override
  public void run(@NonNull ApplicationArguments args) {
    DestinatarioId id = new DestinatarioId(TipoDestinatario.ADMINISTRADOR, adminId);
    if (destinatarioRepository.existsById(id)) {
      return;
    }

    Destinatario admin = new Destinatario(
      TipoDestinatario.ADMINISTRADOR,
      adminId,
      adminAlias,
      new MedioContacto(TipoMedioContacto.CORREO, adminEmail)
    );
    destinatarioRepository.save(admin);
    log.info("Destinatario administrador inicializado | adminId={} email={}", adminId, adminEmail);
  }
}
