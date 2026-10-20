package ar.edu.utn.frba.ddsi.donaciones.events;

import ar.edu.utn.frba.ddsi.donaciones.dto.usuario.VinculoUsuarioRequest;
import ar.edu.utn.frba.ddsi.donaciones.events.dto.DonacionAsignadaDonanteEvent;
import ar.edu.utn.frba.ddsi.donaciones.events.dto.DonacionAsignadaEntidadEvent;
import ar.edu.utn.frba.ddsi.donaciones.events.dto.DonanteInactivoEvent;
import ar.edu.utn.frba.ddsi.donaciones.events.dto.MensajeBienvenidaEvent;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ServiceUnavailableException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DonacionesEventPublisher {
  private final RabbitTemplate rabbitTemplate;
  private final String exchange;
  private final String donanteInactivoRoutingKey;
  private final String donacionAsignadaEntidadRoutingKey;
  private final String donacionAsignadaDonanteRoutingKey;
  private final String mensajeBienvenidaDonanteRoutingKey;
  private final String mensajeBienvenidaEntidadRoutingKey;
  private final DonacionesEventMapper mapper;

  public DonacionesEventPublisher(
    RabbitTemplate rabbitTemplate,
    @Value("${donatrack.events.exchange}") String exchange,
    @Value("${donatrack.events.routing-keys.inactividad}") String donanteInactivoRoutingKey,
    @Value("${donatrack.events.routing-keys.asignacion-entidad}") String donacionAsignadaEntidadRoutingKey,
    @Value("${donatrack.events.routing-keys.asignacion-donante}") String donacionAsignadaDonanteRoutingKey,
    @Value("${donatrack.events.routing-keys.mensaje-bienvenida-donante}") String mensajeBienvenidaDonanteRoutingKey,
    @Value("${donatrack.events.routing-keys.mensaje-bienvenida-entidad}") String mensajeBienvenidaEntidadRoutingKey,
    DonacionesEventMapper mapper
  ) {
    this.rabbitTemplate = rabbitTemplate;
    this.exchange = exchange;
    this.donanteInactivoRoutingKey = donanteInactivoRoutingKey;
    this.donacionAsignadaEntidadRoutingKey = donacionAsignadaEntidadRoutingKey;
    this.donacionAsignadaDonanteRoutingKey = donacionAsignadaDonanteRoutingKey;
    this.mensajeBienvenidaDonanteRoutingKey = mensajeBienvenidaDonanteRoutingKey;
    this.mensajeBienvenidaEntidadRoutingKey = mensajeBienvenidaEntidadRoutingKey;
    this.mapper = mapper;
  }

  public void publicarNotificacionUsuarioInactivo(PersonaHumana donante) {
    DonanteInactivoEvent event = this.mapper.toEvent(donante);
    try {
      this.rabbitTemplate.convertAndSend(exchange, donanteInactivoRoutingKey, event);
    } catch (AmqpException e) {
      throw new ServiceUnavailableException("Hubo un error enviando el evento de donante inactivo a RabbitMQ: ", e);
    }
  }

  public void publicarNotificacionUsuarioInactivo(PersonaJuridica donante) {
    DonanteInactivoEvent event = this.mapper.toEvent(donante);
    try {
      this.rabbitTemplate.convertAndSend(exchange, donanteInactivoRoutingKey, event);
    } catch (AmqpException e) {
      throw new ServiceUnavailableException("Hubo un error enviando el evento de donante inactivo a RabbitMQ:", e);
    }
  }

  public void publicarNotificacionDonacionRecibida(EntidadBeneficiaria entidadBeneficiaria, Necesidad necesidad) {
    DonacionAsignadaEntidadEvent event = this.mapper.toEvent(entidadBeneficiaria, necesidad);
    try {
      this.rabbitTemplate.convertAndSend(exchange, donacionAsignadaEntidadRoutingKey, event);
    } catch (AmqpException e) {
      throw new ServiceUnavailableException("Hubo un error enviando el evento de donación asignada a una entidad: ", e);
    }
  }

  public void publicarNotificacionDonacionAsignada(PersonaJuridica donante, Necesidad necesidad) {
    DonacionAsignadaDonanteEvent event = this.mapper.toEvent(donante, necesidad);
    try {
      this.rabbitTemplate.convertAndSend(exchange, donacionAsignadaDonanteRoutingKey, event);
    } catch (AmqpException e) {
      throw new ServiceUnavailableException("Hubo un error enviando el evento de donación asignada a una persona donante: ", e);
    }
  }

  public void publicarNotificacionDonacionAsignada(PersonaHumana donante, Necesidad necesidad) {
    DonacionAsignadaDonanteEvent event = this.mapper.toEvent(donante, necesidad);
    log.info("Publicando evento de donación asignada a una persona donante de tipo {} con id {}", event.destinatario().tipoDestinatario(), event.destinatario().id());
    try {
      this.rabbitTemplate.convertAndSend(exchange, donacionAsignadaDonanteRoutingKey, event);
    } catch (AmqpException e) {
      throw new ServiceUnavailableException("Hubo un error enviando el evento de donación asignada a una persona donante: ", e);
    }
  }

  public void publicarNotificacionBienvenida(PersonaHumana donante, VinculoUsuarioRequest usuarioRequest) {
    MensajeBienvenidaEvent event = this.mapper.toEventHumana(donante, usuarioRequest);
    try {
      this.rabbitTemplate.convertAndSend(exchange, mensajeBienvenidaDonanteRoutingKey, event);
    } catch (AmqpException e) {
      throw new ServiceUnavailableException("Hubo un error enviando el evento de donante inactivo a RabbitMQ: ", e);
    }
  }

  public void publicarNotificacionBienvenida(PersonaJuridica donante, VinculoUsuarioRequest usuarioRequest) {
    MensajeBienvenidaEvent event = this.mapper.toEventJuridica(donante, usuarioRequest);
    try {
      this.rabbitTemplate.convertAndSend(exchange, mensajeBienvenidaDonanteRoutingKey, event);
    } catch (AmqpException e) {
      throw new ServiceUnavailableException("Hubo un error enviando el evento de donante inactivo a RabbitMQ: ", e);
    }
  }

  public void publicarNotificacionBienvenida(EntidadBeneficiaria entidad, VinculoUsuarioRequest usuarioRequest) {
    MensajeBienvenidaEvent event = this.mapper.toEventEntidad(entidad, usuarioRequest);
    try {
      this.rabbitTemplate.convertAndSend(exchange, mensajeBienvenidaEntidadRoutingKey, event);
    } catch (AmqpException e) {
      throw new ServiceUnavailableException("Hubo un error enviando el evento de donante inactivo a RabbitMQ: ", e);
    }
  }
}
