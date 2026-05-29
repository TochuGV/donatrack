package ar.edu.utn.frba.ddsi.notificaciones.listeners;

import ar.edu.utn.frba.ddsi.common.events.NotificacionEvent;
import ar.edu.utn.frba.ddsi.common.events.QueueNames;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificadorService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class NotificacionListener {

  private final NotificadorService notificador;

  public NotificacionListener(NotificadorService notificador) {
    this.notificador = notificador;
  }

  @RabbitListener(queues = QueueNames.NOTIFICACIONES)
  public void procesarNotificacion(NotificacionEvent evento) {
    MedioContacto medio = new MedioContacto(
        TipoMedioContacto.valueOf(evento.tipoContacto()),
        evento.valorContacto()
    );
    Destinatario destinatario = new Destinatario(evento.alias(), medio);
    notificador.notificar(destinatario, evento.mensaje());
  }
}