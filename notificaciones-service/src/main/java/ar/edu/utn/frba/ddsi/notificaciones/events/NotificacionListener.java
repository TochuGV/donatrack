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
    String mensaje = "Tu ruta ha comenzado. Seguimiento: " + evento.enlaceSeguimiento();
    procesarNotificacion(evento.alias(), evento.medioContacto(), mensaje);
  }

  @RabbitListener(queues = "${donatrack.events.queues.ruta-inicio-entidad-beneficiaria}")
  public void procesarNotificacionInicioRutaEntidad(InicioDeRutaEntidadBeneficiariaEvent evento) {
    String mensaje = "La ruta para la entrega ha comenzado. Seguimiento: " + evento.enlaceSeguimiento();
    procesarNotificacion(evento.alias(), evento.medioContacto(), mensaje);
  }

  @RabbitListener(queues = "${donatrack.events.queues.entrega-exitosa-donante}")
  public void procesarNotificacionEntregaExitosaDonante(EntregaExitosaDonanteEvent evento) {
    String comprobante = (evento.comprobante() != null)
      ? (evento.comprobante().fecha() + " " + evento.comprobante().hora())
      : "fecha/hora desconocida";
    String mensaje = "Tu entrega (ID: " + evento.entrega() + ") fue entregada correctamente a: " + evento.entidadBeneficiaria()
      + ". Comprobante: " + comprobante;
    procesarNotificacion(evento.alias(), evento.medioContacto(), mensaje);
  }

  @RabbitListener(queues = "${donatrack.events.queues.entrega-exitosa-entidad-beneficiaria}")
  public void procesarNotificacionEntregaExitosaEntidad(EntregaExitosaEntidadBeneficiariaEvent evento) {
    String comprobante = (evento.comprobante() != null)
      ? (evento.comprobante().fecha() + " " + evento.comprobante().hora())
      : "fecha/hora desconocida";
    String mensaje = "La entrega (ID: " + evento.entrega() + ") fue recibida correctamente. Donante: " + evento.donante()
      + ". Comprobante: " + comprobante;
    procesarNotificacion(evento.alias(), evento.medioContacto(), mensaje);
  }

  @RabbitListener(queues = "${donatrack.events.queues.entrega-no-satisfactoria-donante}")
  public void procesarNotificacionEntregaNoSatisfactoriaDonante(EntregaNoSatisfactoriaDonanteEvent evento) {
    String mensaje = "No se pudo completar la entrega (ID: " + evento.entrega() + "): " + evento.motivo();
    procesarNotificacion(evento.alias(), evento.medioContacto(), mensaje);
  }

  @RabbitListener(queues = "${donatrack.events.queues.entrega-no-satisfactoria-entidad-beneficiaria}")
  public void procesarNotificacionEntregaNoSatisfactoriaEntidad(EntregaNoSatisfactoriaEntidadBeneficiariaEvent evento) {
    String mensaje = "No se pudo completar la entrega (ID: " + evento.entrega() + "): " + evento.motivo();
    procesarNotificacion(evento.alias(), evento.medioContacto(), mensaje);
  }

  @RabbitListener(queues = "${donatrack.events.queues.entrega-no-satisfactoria-admin}")
  public void procesarNotificacionEntregaNoSatisfactoriaAdmin(EntregaNoSatisfactoriaAdminEvent evento) {
    String mensaje = "Alerta: entrega fallida (ID: " + evento.entrega() + "): " + evento.motivo();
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