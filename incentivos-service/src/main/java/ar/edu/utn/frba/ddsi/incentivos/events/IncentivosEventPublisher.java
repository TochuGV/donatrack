package ar.edu.utn.frba.ddsi.incentivos.events;

import ar.edu.utn.frba.ddsi.incentivos.events.dto.CategoriaCambiadaEvent;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.MedioContactoEvent;
import ar.edu.utn.frba.ddsi.incentivos.events.dto.MisionCumplidaEvent;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.categoria.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class IncentivosEventPublisher {
  private final RabbitTemplate rabbitTemplate;
  private final String exchange;
  private final String misionCumplidaRoutingKey;
  private final String categoriaCambiadaRoutingKey;

  public IncentivosEventPublisher(
    RabbitTemplate rabbitTemplate,
    @Value("${donatrack.events.exchange}") String exchange,
    @Value("${donatrack.events.routing-keys.mision-cumplida}") String misionCumplidaRoutingKey,
    @Value("${donatrack.events.routing-keys.cambio-categoria}") String categoriaCambiadaRoutingKey
    ) {
    this.rabbitTemplate = rabbitTemplate;
    this.exchange = exchange;
    this.misionCumplidaRoutingKey = misionCumplidaRoutingKey;
    this.categoriaCambiadaRoutingKey = categoriaCambiadaRoutingKey;
  }

  public void publicarNotificacionMisionCumplida(Donante donante, Mision mision) {
    MisionCumplidaEvent event = toEvent(donante, mision);
    try {
      this.rabbitTemplate.convertAndSend(exchange, misionCumplidaRoutingKey, event);
    } catch (AmqpException e) {
      System.err.println("Hubo un error enviando el evento de misión cumplida a RabbitMQ: " + e.getMessage());
    }
  }
  
  public void publicarNotificacionCambioCategoria(Donante donante, Categoria categoria) {
    CategoriaCambiadaEvent event = toEvent(donante, categoria);
    try {
      this.rabbitTemplate.convertAndSend(exchange, categoriaCambiadaRoutingKey, event);
    } catch (AmqpException e) {
      System.err.println("Hubo un error enviando el evento de cambio de categoría a RabbitMQ: " + e.getMessage());
    }
  }

  private MisionCumplidaEvent toEvent(Donante donante, Mision mision) {
    return new MisionCumplidaEvent(
      donante.getNombre(),
      toEvent(donante.getMedioContacto()),
      mision.getTipo().toString()
    );
  }

  private CategoriaCambiadaEvent toEvent(Donante donante, Categoria categoria) {
    return new CategoriaCambiadaEvent(
      donante.getNombre(),
      toEvent(donante.getMedioContacto()),
      categoria.getNombre()
    );
  }

  private MedioContactoEvent toEvent(MedioContacto medio) {
    return new MedioContactoEvent(
      medio.getTipo().name(),
      medio.getValor()
    );
  }
}
