package ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.mocks;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.CanalNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.ResultadoEnvio;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;

public class SMSMock implements CanalNotificacion {
  @Override
  public ResultadoEnvio contactar(Notificacion notificacion){
    System.out.println("Simulando envío de SMS a " + notificacion.getDestinatario().getAlias() + ": " + notificacion.getMensaje());
    return ResultadoEnvio.exito();
  }
}
