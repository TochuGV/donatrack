package ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.mocks;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.CanalNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;

public class WhatsappMock implements CanalNotificacion {
  @Override
  public String contactar(Notificacion notificacion){
    System.out.println("Simulando envío de WPP a " + notificacion.getDestinatario().getAlias() + ": " + notificacion.getMensaje());
    return null;
  }
}
