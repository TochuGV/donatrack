package ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.mock;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import org.springframework.stereotype.Component;

@Component
public class MockConnector {
  public void simularEnvio(Notificacion notificacion) {
    Destinatario destinatario = notificacion.getDestinatario();
    System.out.println("Simulando envío de " + destinatario.getMedioContacto().getTipo() + " a " + notificacion.getDestinatario().getAlias() + ": " + notificacion.getMensaje());
  }
}
