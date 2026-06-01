package ar.edu.utn.frba.ddsi.donaciones.publishers;

import ar.edu.utn.frba.ddsi.common.events.NotificacionEvent;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DonacionesEventPublisher {
  private final RabbitTemplate rabbitTemplate;
//TODO: Como sabes a cual medio de contacto enviar?
  public void publicarNotificacionDonacionAsignada(PersonaJuridica donante, Necesidad necesidad){

    NotificacionEvent eventoDonante = new NotificacionEvent(
        donante.getRazonSocial(),
        donante.obtenerMediosContacto().getFirst().getTipo().name(),
        donante.obtenerMediosContacto().getFirst().getValor(),
        "Una Donacion fue asignada a : " + necesidad.getEntidadBeneficiaria().getRazonSocial()
    );
    this.rabbitTemplate.convertAndSend("notificaciones.queue", eventoDonante);

  }

  public void publicarNotificacionDonacionAsignada(PersonaHumana donante, Necesidad necesidad){
    /*NotificacionEvent eventoDonante = new NotificacionEvent(
        donante.getNombre(),
        donante.obtenerMedioFavorito().getTipo().name(),
        donante.obtenerMedioFavorito().getValor(),
        "Una Donacion fue asignada a : " + necesidad.getEntidadBeneficiaria().getRazonSocial()
    );
    this.rabbitTemplate.convertAndSend("notificaciones.queue", eventoDonante);*/
    NotificacionEvent eventoDonante = new NotificacionEvent(
        donante.getNombre(),
        donante.obtenerMediosContacto().getFirst().getTipo().name(),
        donante.obtenerMediosContacto().getFirst().getValor(),
        "Una Donacion fue asignada a : " + necesidad.getEntidadBeneficiaria().getRazonSocial()
    );
    this.rabbitTemplate.convertAndSend("notificaciones.queue", eventoDonante);
  }

  //TODO: Como sabes a cual medio de contacto enviar?
  public void publicarNotificacionDonacionRecibida(EntidadBeneficiaria entidad, Necesidad necesidad){
    NotificacionEvent eventoBeneficiario = new NotificacionEvent(
        entidad.getRazonSocial(),
        entidad.obtenerRepresentantes().getFirst().getMedioContacto().getTipo().name(),
        entidad.obtenerRepresentantes().getFirst().getMedioContacto().getValor(),
        "Se les ha asignado una nueva donación para cubrir la necesidad: " + necesidad.getDescripcion()
    );
    this.rabbitTemplate.convertAndSend("notificaciones.queue", eventoBeneficiario);
  }

  public void publicarNotificacionUsuarioInactivo(PersonaJuridica donante){
    NotificacionEvent eventoDonante = new NotificacionEvent(
        donante.getRazonSocial(),
        donante.obtenerMediosContacto().getFirst().getTipo().name(),
        donante.obtenerMediosContacto().getFirst().getValor(),
        "¡No has realizado donaciones en los últimos 20 dias! ¡Te extrañamos!"
    );

  }

  public void publicarNotificacionUsuarioInactivo(PersonaHumana donante){
    NotificacionEvent eventoDonante = new NotificacionEvent(
        donante.getNombre(),
        donante.obtenerMediosContacto().getFirst().getTipo().name(),
        donante.obtenerMediosContacto().getFirst().getValor(),
        "¡No has realizado donaciones en los últimos 20 días! ¡Te extrañanamos!"
    );
  }

}
