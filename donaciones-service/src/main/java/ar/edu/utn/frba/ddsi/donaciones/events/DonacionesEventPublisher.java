package ar.edu.utn.frba.ddsi.donaciones.events;

import ar.edu.utn.frba.ddsi.donaciones.events.dto.DonacionAsignadaDonanteEvent;
import ar.edu.utn.frba.ddsi.donaciones.events.dto.DonacionAsignadaEntidadEvent;
import ar.edu.utn.frba.ddsi.donaciones.events.dto.DonanteInactivoEvent;
import ar.edu.utn.frba.ddsi.donaciones.events.dto.MedioContactoEvent;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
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

  public DonacionesEventPublisher(
    RabbitTemplate rabbitTemplate,
    @Value("${donatrack.events.exchange}") String exchange,
    @Value("${donatrack.events.routing-keys.inactividad}") String donanteInactivoRoutingKey,
    @Value("${donatrack.events.routing-keys.asignacion-entidad}") String donacionAsignadaEntidadRoutingKey,
    @Value("${donatrack.events.routing-keys.asignacion-donante}") String donacionAsignadaDonanteRoutingKey
  ){
    this.rabbitTemplate = rabbitTemplate;
    this.exchange = exchange;
    this.donanteInactivoRoutingKey = donanteInactivoRoutingKey;
    this.donacionAsignadaEntidadRoutingKey = donacionAsignadaEntidadRoutingKey;
    this.donacionAsignadaDonanteRoutingKey = donacionAsignadaDonanteRoutingKey;
  }
  //"¡No has realizado donaciones en los últimos 20 dias! ¡Te extrañamos!"
  public void publicarNotificacionUsuarioInactivo(PersonaHumana donante){
    DonanteInactivoEvent event = toEvent(donante);
    try {
      this.rabbitTemplate.convertAndSend(exchange, donanteInactivoRoutingKey, event);
    } catch (AmqpException e) {
      System.err.println("Hubo un error enviando el evento de donante inactivo a RabbitMQ: " + e.getMessage());
    }
  }
  //"¡No has realizado donaciones en los últimos 20 dias! ¡Te extrañamos!"
  public void publicarNotificacionUsuarioInactivo(PersonaJuridica donante){
    DonanteInactivoEvent event = toEvent(donante);
    try {
      this.rabbitTemplate.convertAndSend(exchange, donanteInactivoRoutingKey, event);
    } catch (AmqpException e) {
      System.err.println("Hubo un error enviando el evento de donante inactivo a RabbitMQ: " + e.getMessage());
    }
  }
  //"Se les ha asignado una nueva donación para cubrir la necesidad: " + necesidad.getDescripcion()
  public void publicarNotificacionDonacionRecibida(EntidadBeneficiaria entidadBeneficiaria, Necesidad necesidad){
    DonacionAsignadaEntidadEvent event = toEvent(entidadBeneficiaria, necesidad);
    try {
      this.rabbitTemplate.convertAndSend(exchange, donacionAsignadaEntidadRoutingKey, event);
    } catch (AmqpException e) {
      System.err.println("Hubo un error enviando el evento de donación asignada a una entidad: " + e.getMessage());
    }
  }
  //"Una donación fue asignada a: " + necesidad.getEntidadBeneficiaria().getRazonSocial()
  public void publicarNotificacionDonacionAsignada(PersonaJuridica donante, Necesidad necesidad){
    DonacionAsignadaDonanteEvent event = toEvent(donante, necesidad);
    try {
      this.rabbitTemplate.convertAndSend(exchange, donacionAsignadaDonanteRoutingKey, event);
    } catch (AmqpException e) {
      System.err.println("Hubo un error enviando el evento de donación asignada a una persona donante: " + e.getMessage());
    }
  }
  //"Una donación fue asignada a: " + necesidad.getEntidadBeneficiaria().getRazonSocial()
  public void publicarNotificacionDonacionAsignada(PersonaHumana donante, Necesidad necesidad){
    DonacionAsignadaDonanteEvent event = toEvent(donante, necesidad);
    try {
      this.rabbitTemplate.convertAndSend(exchange, donacionAsignadaDonanteRoutingKey, event);
    } catch (AmqpException e) {
      System.err.println("Hubo un error enviando el evento de donación asignada a una persona donante: " + e.getMessage());
    }
  }

  private DonanteInactivoEvent toEvent(PersonaJuridica donante) {
    return new DonanteInactivoEvent(
      donante.getRazonSocial(),
      toEvent(donante.obtenerMediosContacto().getFirst())
    );
  }

  private DonanteInactivoEvent toEvent(PersonaHumana donante) {
    return new DonanteInactivoEvent(
      donante.getNombre(),
      toEvent(donante.obtenerMedioContactoPreferido())
    );
  }

  private DonacionAsignadaEntidadEvent toEvent(EntidadBeneficiaria entidadBeneficiaria, Necesidad necesidad) {
    return new DonacionAsignadaEntidadEvent(
      entidadBeneficiaria.getRazonSocial(),
      toEvent(entidadBeneficiaria.obtenerRepresentantes().getFirst().getMedioContacto()),
      necesidad.getDescripcion()
    );
  }

  private DonacionAsignadaDonanteEvent toEvent(PersonaHumana donante, Necesidad necesidad) {
    return new DonacionAsignadaDonanteEvent(
      donante.getNombre(),
      toEvent(donante.obtenerMedioContactoPreferido()),
      necesidad.getEntidadBeneficiaria().getRazonSocial()
    );
  }

  private DonacionAsignadaDonanteEvent toEvent(PersonaJuridica donante, Necesidad necesidad) {
    return new DonacionAsignadaDonanteEvent(
      donante.getRazonSocial(),
      toEvent(donante.obtenerMediosContacto().getFirst()),
      necesidad.getEntidadBeneficiaria().getRazonSocial()
    );
  }

  private MedioContactoEvent toEvent(MedioContacto medio) {
    return new MedioContactoEvent(
      medio.getTipo().name(),
      medio.getValor()
    );
  }
}
