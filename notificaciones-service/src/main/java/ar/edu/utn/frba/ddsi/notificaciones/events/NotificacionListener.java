package ar.edu.utn.frba.ddsi.notificaciones.events;

import ar.edu.utn.frba.ddsi.notificaciones.events.dto.*;
import ar.edu.utn.frba.ddsi.notificaciones.events.dto.donaciones.*;
import ar.edu.utn.frba.ddsi.notificaciones.events.dto.incentivos.*;
import ar.edu.utn.frba.ddsi.notificaciones.events.dto.logistica.*;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificadorService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class NotificacionListener {
  private final NotificadorService notificadorService;

  @RabbitListener(queues = "${donatrack.events.queues.inactividad}")
  public void procesarNotificacionDonanteInactivo(DonanteInactivoEvent evento) {
    String mensaje = "¡No has realizado donaciones en los últimos 20 dias! ¡Te extrañamos!";
    procesarNotificacion(evento.alias(), evento.medioContacto(), mensaje);
  }

  @RabbitListener(queues = "${donatrack.events.queues.asignacion-entidad}")
  public void procesarNotificacionAsignacionEntidad(DonacionAsignadaEntidadEvent evento) {
    String mensaje = "Se les ha asignado una nueva donación para cubrir la necesidad: " + evento.descripcionNecesidad(); // TODO: No necesitaría la donación en particular?
    procesarNotificacion(evento.alias(), evento.medioContacto(), mensaje);
  }

  @RabbitListener(queues = "${donatrack.events.queues.asignacion-donante}")
  public void procesarNotificacionAsignacionDonante(DonacionAsignadaDonanteEvent evento) {
    String mensaje = "Una donación fue asignada a: " + evento.razonSocialEntidad(); // TODO: No necesitaría la donación en particular?
    procesarNotificacion(evento.alias(), evento.medioContacto(), mensaje);
  }

  @RabbitListener(queues = "${donatrack.events.queues.mision-cumplida}")
  public void procesarNotificacionMisionCumplida(MisionCumplidaEvent evento) {
    String mensaje = "¡Felicidades! Completaste la misión: " + evento.nombreMision();
    procesarNotificacion(evento.alias(), evento.medioContacto(), mensaje);
  }

  @RabbitListener(queues = "${donatrack.events.queues.cambio-categoria}")
  public void procesarNotificacionCambioCategoria(CategoriaCambiadaEvent evento) {
    String mensaje = "¡Excelente! Ascendiste a categoría: " + evento.nombreNuevaCategoria();
    procesarNotificacion(evento.alias(), evento.medioContacto(), mensaje);
  }

  @RabbitListener(queues = "${donatrack.events.queues.ruta-inicio-donante}")
  public void procesarNotificacionInicioRutaDonante(InicioDeRutaDonanteEvent evento) {
    String donaciones = evento.donaciones().stream()
      .map(donacion -> "#" + donacion.id())
      .collect(Collectors.joining(", "));

    String mensaje = String.format(
      "¡El camión ya inició su recorrido! Tus donaciones (%s) están en camino. Podés seguir el trayecto en: %s",
      donaciones,
      evento.enlaceSeguimiento() != null ? evento.enlaceSeguimiento() : "Enlace no disponible"
    );
    procesarNotificacion(evento.alias(), evento.medioContacto(), mensaje);
  }

  @RabbitListener(queues = "${donatrack.events.queues.ruta-inicio-entidad-beneficiaria}")
  public void procesarNotificacionInicioRutaEntidad(InicioDeRutaEntidadBeneficiariaEvent evento) {
    String donaciones = evento.donaciones().stream()
      .map(donacion -> "#" + donacion.id())
      .collect(Collectors.joining(", "));

    String mensaje = String.format(
      "¡El camión ya inició su recorrido! Las donaciones (%s) van en camino a su establecimiento. Podés seguir el trayecto en: %s",
      donaciones,
      evento.enlaceSeguimiento() != null ? evento.enlaceSeguimiento() : "Enlace no disponible"
    );
    procesarNotificacion(evento.alias(), evento.medioContacto(), mensaje);
  }

  @RabbitListener(queues = "${donatrack.events.queues.entrega-exitosa-donante}")
  public void procesarNotificacionEntregaExitosaDonante(EntregaExitosaDonanteEvent evento) {
    String donaciones = evento.donaciones().stream()
      .map(donacion -> "#" + donacion.id())
      .collect(Collectors.joining(", "));

    String comprobante = "N/A";
    if (evento.comprobante() != null) {
      String hora = LocalTime.parse(evento.comprobante().hora()).format(DateTimeFormatter.ofPattern("HH:mm:ss"));
      String fechaHora = evento.comprobante().fecha() + " " + hora;
      String camionResponsable = (evento.comprobante().camion() != null) ? evento.comprobante().camion().patente() : "Desconocido"; // FIXME: Por ahora solo es la patente.
      comprobante = String.format("%s (Camión: %s)", fechaHora, camionResponsable);
    }

    String mensaje = String.format(
      "¡La entrega fue recibida! Tu entrega (#%d) con destino a %s fue completada correctamente. Entidad beneficiaria: %s. Donaciones entregadas: (%s). Comprobante: %s",
      evento.entrega().id(),
      evento.entrega().destino().calle(),
      evento.entidadBeneficiaria(),
      donaciones,
      comprobante
    );
    procesarNotificacion(evento.alias(), evento.medioContacto(), mensaje);
  }

  @RabbitListener(queues = "${donatrack.events.queues.entrega-exitosa-entidad-beneficiaria}")
  public void procesarNotificacionEntregaExitosaEntidad(EntregaExitosaEntidadBeneficiariaEvent evento) {
    String donaciones = evento.donaciones().stream()
      .map(donacion -> "#" + donacion.id())
      .collect(Collectors.joining(", "));

    String comprobante = "N/A";
    if (evento.comprobante() != null) {
      String hora = LocalTime.parse(evento.comprobante().hora()).format(DateTimeFormatter.ofPattern("HH:mm:ss"));
      String fechaHora = evento.comprobante().fecha() + " " + hora;
      String camionResponsable = (evento.comprobante().camion() != null) ? evento.comprobante().camion().patente() : "Desconocido"; // FIXME: Por ahora solo es la patente.
      comprobante = String.format("%s (Camión: %s)", fechaHora, camionResponsable);
    }

    String mensaje = String.format(
      "¡Recibiste una entrega! La entrega (#%d) con destino a %s fue recibida correctamente. Donante: %s. Donaciones recibidas: (%s). Comprobante: %s",
      evento.entrega().id(),
      evento.entrega().destino().calle(),
      evento.donante(),
      donaciones,
      comprobante
    );

    procesarNotificacion(evento.alias(), evento.medioContacto(), mensaje);
  }

  @RabbitListener(queues = "${donatrack.events.queues.entrega-no-satisfactoria-donante}")
  public void procesarNotificacionEntregaNoSatisfactoriaDonante(EntregaNoSatisfactoriaDonanteEvent evento) {
    String donaciones = evento.donaciones().stream()
      .map(donacion -> "#" + donacion.id())
      .collect(Collectors.joining(", "));

    String mensaje = String.format(
      "No se pudo completar la entrega (#%d) con destino a %s. Tus donaciones afectadas: (%s). Motivo: %s",
      evento.entrega().id(),
      evento.entrega().destino().calle(),
      donaciones,
      evento.motivo()
    );

    procesarNotificacion(evento.alias(), evento.medioContacto(), mensaje);
  }

  @RabbitListener(queues = "${donatrack.events.queues.entrega-no-satisfactoria-entidad-beneficiaria}")
  public void procesarNotificacionEntregaNoSatisfactoriaEntidad(EntregaNoSatisfactoriaEntidadBeneficiariaEvent evento) {
    String donaciones = evento.donaciones().stream()
      .map(donacion -> "#" + donacion.id())
      .collect(Collectors.joining(", "));

    String mensaje = String.format(
      "No se pudo completar la entrega (#%d) con destino a %s. Las donaciones esperadas: (%s). Motivo: %s",
      evento.entrega().id(),
      evento.entrega().destino().calle(),
      donaciones,
      evento.motivo()
    );
    procesarNotificacion(evento.alias(), evento.medioContacto(), mensaje);
  }

  @RabbitListener(queues = "${donatrack.events.queues.entrega-no-satisfactoria-admin}")
  public void procesarNotificacionEntregaNoSatisfactoriaAdmin(EntregaNoSatisfactoriaAdminEvent evento) {
    String mensaje = String.format(
      "ALERTA: Entrega fallida (#%d) con destino a %s. Motivo: %s",
      evento.entrega().id(),
      evento.entrega().destino().calle(),
      evento.motivo()
    );

    // TODO: Se podrían incluir el listado donaciones que no fueron entregadas.
    // Actualmente no hay destinatario/medio incluido en el evento admin.
    // Implementación mínima: registrar la alerta en logs; si quieres notificar a admins vía NotificadorService,
    // necesitas proporcionar un Destinatario o configurar un medio/alias de admin en propiedades.
    System.err.println(mensaje);
    // TODO: si existe un contacto de admin configurado, usar notificadorService.notificar(destinatario, mensaje);
  }

  private void procesarNotificacion(String alias, MedioContactoEvent medioContacto, String mensaje) {
    MedioContacto medio = new MedioContacto(
      TipoMedioContacto.valueOf(medioContacto.tipo()),
      medioContacto.valor()
    );
    Destinatario destinatario = new Destinatario(alias, medio);
    notificadorService.notificar(destinatario, mensaje);
  }
}