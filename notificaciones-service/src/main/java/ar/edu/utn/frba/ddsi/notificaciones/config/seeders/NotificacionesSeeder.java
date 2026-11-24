package ar.edu.utn.frba.ddsi.notificaciones.config.seeders;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.DestinatarioId;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.TipoDestinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.DestinatarioRepository;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.NotificacionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@Order(2)
@RequiredArgsConstructor
public class NotificacionesSeeder implements ApplicationRunner {

  private final DestinatarioRepository destinatarioRepository;
  private final NotificacionRepository notificacionRepository;

  @Value("${donatrack.admin.notificacion.id:1}")
  private Long adminId;

  @Override
  @Transactional
  public void run(@NonNull ApplicationArguments args) {
    if (notificacionRepository.count() > 0) {
      log.info("Carga inicial de notificaciones históricas omitida | motivo=ya_existen");
      return;
    }

    Destinatario admin = destinatarioRepository
        .findById(new DestinatarioId(TipoDestinatario.ADMINISTRADOR, adminId))
        .orElse(null);

    // Donantes Humanos (IDs 1..5 alineados con DonacionEntidadSeeder)
    Destinatario ph1 = asegurarDestinatario(TipoDestinatario.DONANTE_HUMANO, 1L, "Juan Pérez", "juan.perez@gmail.com");
    Destinatario ph2 = asegurarDestinatario(TipoDestinatario.DONANTE_HUMANO, 2L, "Lucía Fernández", "lucia.fernandez@gmail.com");
    Destinatario ph3 = asegurarDestinatario(TipoDestinatario.DONANTE_HUMANO, 3L, "Martín Gómez", "martin.gomez@gmail.com");
    Destinatario ph4 = asegurarDestinatario(TipoDestinatario.DONANTE_HUMANO, 4L, "Sofía Díaz", "sofia.diaz@gmail.com");
    Destinatario ph5 = asegurarDestinatario(TipoDestinatario.DONANTE_HUMANO, 5L, "Nicolás Romero", "nicolas.romero@gmail.com");

    // Donantes Jurídicos (IDs 1..5 alineados con DonacionEntidadSeeder)
    Destinatario pj1 = asegurarDestinatario(TipoDestinatario.DONANTE_JURIDICO, 1L, "Distribuidora Solidaria S.A.", "contacto@distribuidorasolidaria.com");
    Destinatario pj2 = asegurarDestinatario(TipoDestinatario.DONANTE_JURIDICO, 2L, "Textiles del Sur S.R.L.", "contacto@textilesdelsur.com");
    Destinatario pj3 = asegurarDestinatario(TipoDestinatario.DONANTE_JURIDICO, 3L, "Supermercados Norte S.A.", "contacto@superconorte.com");
    Destinatario pj4 = asegurarDestinatario(TipoDestinatario.DONANTE_JURIDICO, 4L, "Muebles La Económica S.R.L.", "contacto@lamueblera.com");
    Destinatario pj5 = asegurarDestinatario(TipoDestinatario.DONANTE_JURIDICO, 5L, "Panificadora Central S.A.", "contacto@panificadoracentral.com");

    // Entidades Beneficiarias (IDs 1..5 alineados con DonacionEntidadSeeder)
    Destinatario eb1 = asegurarDestinatario(TipoDestinatario.ENTIDAD_BENEFICIARIA, 1L, "Comedor Los Piletones", "walterhugoelperro@gmail.com");
    Destinatario eb2 = asegurarDestinatario(TipoDestinatario.ENTIDAD_BENEFICIARIA, 2L, "Comedor San Cayetano", "comedorsancayetano@gmail.com");
    Destinatario eb3 = asegurarDestinatario(TipoDestinatario.ENTIDAD_BENEFICIARIA, 3L, "Hogar de Día Esperanza", "hogaresperanza@gmail.com");
    Destinatario eb4 = asegurarDestinatario(TipoDestinatario.ENTIDAD_BENEFICIARIA, 4L, "Merendero El Progreso", "merenderoprogreso@gmail.com");
    Destinatario eb5 = asegurarDestinatario(TipoDestinatario.ENTIDAD_BENEFICIARIA, 5L, "Fundación Manos Solidarias", "manossolidarias@gmail.com");

    List<Notificacion> notificaciones = new ArrayList<>();

    if (admin != null) {
      notificaciones.add(crearNotificacion(admin,
          "Entrega fallida reportada: 24 packs de Galletitas de Agua para Hogar de Día Esperanza quedaron pendientes de reingreso a depósito.",
          false));
      notificaciones.add(crearNotificacion(admin,
          "El camión IJ789KL (chofer Martín Ríos) inició su recorrido hacia Merendero El Progreso y Comedor San Cayetano.",
          false));
      notificaciones.add(crearNotificacion(admin,
          "Tenés 4 donaciones con asignación realizada listas para incluir en la próxima planificación de rutas.",
          true));
    }

    // Notificaciones coherentes para donantes
    notificaciones.add(crearNotificacion(ph1,
        "¡Gracias, Juan! Merendero El Progreso confirmó la recepción de tus 110 mochilas escolares.",
        true));
    notificaciones.add(crearNotificacion(ph1,
        "¡Subiste a la categoría Sostenedor! Desbloqueaste la insignia Impacto Real por tus entregas confirmadas.",
        false));

    notificaciones.add(crearNotificacion(ph2,
        "¡Completaste la misión Explorador de Causas! Te falta solo una entrega confirmada para ascender a Sostenedor.",
        true));
    notificaciones.add(crearNotificacion(ph2,
        "Tu donación #1 de 40 packs de leche larga vida ya está en traslado hacia Comedor San Cayetano (camión IJ789KL). Podés seguir el viaje desde el mapa.",
        false));

    notificaciones.add(crearNotificacion(ph3,
        "Recibimos tu lote de 60 paquetes de fideos secos en el depósito de UTN Medrano. Te vamos a avisar apenas se asigne a una entidad.",
        false));

    notificaciones.add(crearNotificacion(ph4,
        "Tu donación de 20 frazadas de polar fue asignada a Hogar de Día Esperanza y espera planificación de entrega.",
        false));

    notificaciones.add(crearNotificacion(ph5,
        "Tu donación #2 de 20 pares de zapatillas infantiles está en traslado hacia Merendero El Progreso (camión IJ789KL).",
        false));

    notificaciones.add(crearNotificacion(pj1,
        "Comedor Los Piletones confirmó la recepción de 180 packs de leche larga vida. ¡Gracias por sostener la red!",
        true));
    notificaciones.add(crearNotificacion(pj1,
        "¡Alcanzaste la categoría Transformador y liderás el ranking mensual solidario!",
        false));

    notificaciones.add(crearNotificacion(pj2,
        "Comedor San Cayetano confirmó la recepción de 140 camperas térmicas para su campaña de invierno.",
        false));

    notificaciones.add(crearNotificacion(pj3,
        "Tu donación de 50 packs de pañales fue asignada a Comedor Los Piletones y está lista para rutear.",
        false));

    notificaciones.add(crearNotificacion(pj4,
        "Tu donación de 8 sillas de madera fue asignada a Fundación Manos Solidarias.",
        false));

    notificaciones.add(crearNotificacion(pj5,
        "Tu lote de 45 paquetes de pan lactal fue asignado a Merendero El Progreso.",
        false));

    // Notificaciones coherentes para entidades beneficiarias
    notificaciones.add(crearNotificacion(eb1,
        "Se asignaron 50 packs de pañales descartables (Supermercados Norte S.A.) a tu necesidad mensual. Próximamente se coordinará el envío.",
        false));
    notificaciones.add(crearNotificacion(eb1,
        "Se registró la entrega confirmada de 180 packs de leche larga vida de Distribuidora Solidaria S.A.",
        true));

    notificaciones.add(crearNotificacion(eb2,
        "El camión IJ789KL está en camino a tu sede con 40 packs de leche larga vida (Donación #1). Seguí el recorrido en vivo desde tu panel.",
        false));
    notificaciones.add(crearNotificacion(eb2,
        "Se confirmó la recepción de 140 camperas térmicas de Textiles del Sur S.R.L.",
        true));

    notificaciones.add(crearNotificacion(eb3,
        "Se asignaron 20 frazadas de polar (Sofía Díaz) para el hogar. Te avisamos cuando salga el transporte.",
        false));

    notificaciones.add(crearNotificacion(eb4,
        "El camión IJ789KL está en camino a tu sede con 20 pares de zapatillas infantiles (Donación #2).",
        false));
    notificaciones.add(crearNotificacion(eb4,
        "Se registró tu confirmación de entrega de 110 mochilas escolares de Juan Pérez.",
        true));

    notificaciones.add(crearNotificacion(eb5,
        "¡Buenas noticias! Se asignaron 8 sillas de madera (Muebles La Económica S.R.L.) a tu solicitud.",
        false));

    notificacionRepository.saveAll(notificaciones);
    log.info("Destinatarios y notificaciones históricas inicializados | notificaciones={}", notificaciones.size());
  }

  private Destinatario asegurarDestinatario(TipoDestinatario tipo, Long id, String alias, String email) {
    DestinatarioId pk = new DestinatarioId(tipo, id);
    return destinatarioRepository.findById(pk).orElseGet(() ->
        destinatarioRepository.save(new Destinatario(tipo, id, alias, new MedioContacto(TipoMedioContacto.CORREO, email)))
    );
  }

  private Notificacion crearNotificacion(Destinatario destinatario, String mensaje, boolean leida) {
    Notificacion notificacion = new Notificacion(destinatario, mensaje);
    notificacion.marcarComoEnviada();
    if (leida) {
      notificacion.marcarComoLeida();
    }
    return notificacion;
  }
}
