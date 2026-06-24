package ar.edu.utn.frba.ddsi.notificaciones.events;

import ar.edu.utn.frba.ddsi.notificaciones.events.dto.*;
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
    String mensaje = "Se les ha asignado una nueva donación para cubrir la necesidad: " + evento.descripcionNecesidad();
    procesarNotificacion(evento.alias(), evento.medioContacto(), mensaje);
  }

  @RabbitListener(queues = "${donatrack.events.queues.asignacion-donante}")
  public void procesarNotificacionAsignacionDonante(DonacionAsignadaDonanteEvent evento) {
    String mensaje = "Una donación fue asignada a: " + evento.razonSocialEntidad();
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

  private void procesarNotificacion(String alias, MedioContactoEvent medioContacto, String mensaje) {
    MedioContacto medio = new MedioContacto(
      TipoMedioContacto.valueOf(medioContacto.tipo()),
      medioContacto.valor()
    );
    Destinatario destinatario = new Destinatario(alias, medio);
    notificadorService.notificar(destinatario, mensaje);
  }
}