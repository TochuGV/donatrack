package ar.edu.utn.frba.ddsi.donaciones.events;

import ar.edu.utn.frba.ddsi.donaciones.events.dto.DonacionAsignadaDonanteEvent;
import ar.edu.utn.frba.ddsi.donaciones.events.dto.DonacionAsignadaEntidadEvent;
import ar.edu.utn.frba.ddsi.donaciones.events.dto.DonanteInactivoEvent;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DonacionesEventPublisher {
  private final RabbitTemplate rabbitTemplate;
  private final String exchange;
  private final String donanteInactivoRoutingKey;
  private final String donacionAsignadaEntidadRoutingKey;
  private final String donacionAsignadaDonanteRoutingKey;
  private final DonacionesEventMapper mapper;
  private static final Logger logger = LoggerFactory.getLogger(DonacionesEventPublisher.class);

  public DonacionesEventPublisher(
    RabbitTemplate rabbitTemplate,
    @Value("${donatrack.events.exchange}") String exchange,
    @Value("${donatrack.events.routing-keys.inactividad}") String donanteInactivoRoutingKey,
    @Value("${donatrack.events.routing-keys.asignacion-entidad}") String donacionAsignadaEntidadRoutingKey,
    @Value("${donatrack.events.routing-keys.asignacion-donante}") String donacionAsignadaDonanteRoutingKey,
    DonacionesEventMapper mapper
  ) {
    this.rabbitTemplate = rabbitTemplate;
    this.exchange = exchange;
    this.donanteInactivoRoutingKey = donanteInactivoRoutingKey;
    this.donacionAsignadaEntidadRoutingKey = donacionAsignadaEntidadRoutingKey;
    this.donacionAsignadaDonanteRoutingKey = donacionAsignadaDonanteRoutingKey;
    this.mapper = mapper;
  }

  public void publicarNotificacionUsuarioInactivo(PersonaHumana donante) {
    DonanteInactivoEvent event = this.mapper.toEvent(donante);
    try {
      this.rabbitTemplate.convertAndSend(exchange, donanteInactivoRoutingKey, event);
    } catch (AmqpException e) {
      System.err.println("Hubo un error enviando el evento de donante inactivo a RabbitMQ: " + e.getMessage());
    }
  }

  public void publicarNotificacionUsuarioInactivo(PersonaJuridica donante) {
    DonanteInactivoEvent event = this.mapper.toEvent(donante);
    try {
      this.rabbitTemplate.convertAndSend(exchange, donanteInactivoRoutingKey, event);
    } catch (AmqpException e) {
      System.err.println("Hubo un error enviando el evento de donante inactivo a RabbitMQ: " + e.getMessage());
    }
  }

  public void publicarNotificacionDonacionRecibida(EntidadBeneficiaria entidadBeneficiaria, Necesidad necesidad) {
    DonacionAsignadaEntidadEvent event = this.mapper.toEvent(entidadBeneficiaria, necesidad);
    try {
      this.rabbitTemplate.convertAndSend(exchange, donacionAsignadaEntidadRoutingKey, event);
    } catch (AmqpException e) {
      System.err.println("Hubo un error enviando el evento de donación asignada a una entidad: " + e.getMessage());
    }
  }

  public void publicarNotificacionDonacionAsignada(PersonaJuridica donante, Necesidad necesidad) {
    DonacionAsignadaDonanteEvent event = this.mapper.toEvent(donante, necesidad);
    try {
      this.rabbitTemplate.convertAndSend(exchange, donacionAsignadaDonanteRoutingKey, event);
    } catch (AmqpException e) {
      System.err.println("Hubo un error enviando el evento de donación asignada a una persona donante: " + e.getMessage());
    }
  }

  public void publicarNotificacionDonacionAsignada(PersonaHumana donante, Necesidad necesidad) {
    DonacionAsignadaDonanteEvent event = this.mapper.toEvent(donante, necesidad);
    logger.info("Publicando evento de donación asignada a una persona donante de tipo {} con id {}", event.destinatario().tipoDestinatario(), event.destinatario().id());
    try {
      this.rabbitTemplate.convertAndSend(exchange, donacionAsignadaDonanteRoutingKey, event);
    } catch (AmqpException e) {
      System.err.println("Hubo un error enviando el evento de donación asignada a una persona donante: " + e.getMessage());
    }
  }
}
