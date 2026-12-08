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
    publicarEvento(donanteInactivoRoutingKey, event, "donante_inactivo",
      event.destinatario().tipoDestinatario(), event.destinatario().id());
  }

  public void publicarNotificacionUsuarioInactivo(PersonaJuridica donante) {
    DonanteInactivoEvent event = this.mapper.toEvent(donante);
    publicarEvento(donanteInactivoRoutingKey, event, "donante_inactivo",
      event.destinatario().tipoDestinatario(), event.destinatario().id());
  }

  public void publicarNotificacionDonacionRecibida(EntidadBeneficiaria entidadBeneficiaria, Necesidad necesidad) {
    DonacionAsignadaEntidadEvent event = this.mapper.toEvent(entidadBeneficiaria, necesidad);
    publicarEvento(donacionAsignadaEntidadRoutingKey, event, "donacion_asignada_entidad",
      event.destinatario().tipoDestinatario(), event.destinatario().id());
  }

  public void publicarNotificacionDonacionAsignada(PersonaJuridica donante, Necesidad necesidad) {
    DonacionAsignadaDonanteEvent event = this.mapper.toEvent(donante, necesidad);
    publicarEvento(donacionAsignadaDonanteRoutingKey, event, "donacion_asignada_donante",
      event.destinatario().tipoDestinatario(), event.destinatario().id());
  }

  public void publicarNotificacionDonacionAsignada(PersonaHumana donante, Necesidad necesidad) {
    DonacionAsignadaDonanteEvent event = this.mapper.toEvent(donante, necesidad);
    publicarEvento(donacionAsignadaDonanteRoutingKey, event, "donacion_asignada_donante",
      event.destinatario().tipoDestinatario(), event.destinatario().id());
  }

  public void publicarNotificacionBienvenida(PersonaHumana donante, VinculoUsuarioRequest usuarioRequest) {
    MensajeBienvenidaEvent event = this.mapper.toEventHumana(donante, usuarioRequest);
    publicarEvento(mensajeBienvenidaDonanteRoutingKey, event, "mensaje_bienvenida",
      event.destinatario().tipoDestinatario(), event.destinatario().id());
  }

  public void publicarNotificacionBienvenida(PersonaJuridica donante, VinculoUsuarioRequest usuarioRequest) {
    MensajeBienvenidaEvent event = this.mapper.toEventJuridica(donante, usuarioRequest);
    publicarEvento(mensajeBienvenidaDonanteRoutingKey, event, "mensaje_bienvenida",
      event.destinatario().tipoDestinatario(), event.destinatario().id());
  }

  public void publicarNotificacionBienvenida(EntidadBeneficiaria entidad, VinculoUsuarioRequest usuarioRequest) {
    MensajeBienvenidaEvent event = this.mapper.toEventEntidad(entidad, usuarioRequest);
    publicarEvento(mensajeBienvenidaEntidadRoutingKey, event, "mensaje_bienvenida",
      event.destinatario().tipoDestinatario(), event.destinatario().id());
  }

  private void publicarEvento(String routingKey, Object event, String tipoEvento, String tipoDestinatario, Long destinatarioId) {
    try {
      this.rabbitTemplate.convertAndSend(exchange, routingKey, event);
      log.info("Evento publicado en RabbitMQ | tipo={} routingKey={} tipoDestinatario={} destinatarioId={}",
        tipoEvento, routingKey, tipoDestinatario, destinatarioId);
    } catch (AmqpException e) {
      log.error("Error publicando evento en RabbitMQ | tipo={} routingKey={} destinatarioId={}",
        tipoEvento, routingKey, destinatarioId, e);
      throw new ServiceUnavailableException("Hubo un error enviando el evento " + tipoEvento + " a RabbitMQ: ", e);
    }
  }
}
