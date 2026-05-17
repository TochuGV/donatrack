package ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.reales;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.CanalNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;

public class CorreoReal implements CanalNotificacion {
  @Override
  public void contactar(Notificacion notificacion){
    System.out.println("Simulando envío de EMAIL a " + notificacion.getDestinatario().getAlias() + ": " + notificacion.getMensaje());
  }
}
