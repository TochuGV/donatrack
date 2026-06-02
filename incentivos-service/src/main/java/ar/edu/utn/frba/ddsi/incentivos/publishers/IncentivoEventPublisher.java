package ar.edu.utn.frba.ddsi.incentivos.publishers;

import ar.edu.utn.frba.ddsi.common.events.NotificacionEvent;
import ar.edu.utn.frba.ddsi.common.events.QueueNames;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.categoria.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class IncentivoEventPublisher {
  private final RabbitTemplate rabbitTemplate;

  public void publicarNotificacionMisionCumplida(Donante donante, Mision mision) {
    NotificacionEvent evento = new NotificacionEvent(
            donante.getNombre(),
            donante.getMedioContacto().getTipo().toString(),
            donante.getMedioContacto().getValor(),
            "¡Felicidades! Completaste la misión: " + mision.getTipo().toString()
    );
    this.rabbitTemplate.convertAndSend(QueueNames.NOTIFICACIONES, evento);
  }

  public void publicarNotificacionCambioCategoria(Donante donante, Categoria categoria) {
    NotificacionEvent evento = new NotificacionEvent(
            donante.getNombre(),
            donante.getMedioContacto().getTipo().toString(),
            donante.getMedioContacto().getValor(),
            "¡Excelente! Ascendiste a categoría: " + categoria.getNombre()
    );
    this.rabbitTemplate.convertAndSend(QueueNames.NOTIFICACIONES, evento);
  }
}
