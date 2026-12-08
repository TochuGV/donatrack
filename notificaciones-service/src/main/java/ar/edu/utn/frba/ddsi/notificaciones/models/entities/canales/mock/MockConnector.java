package ar.edu.utn.frba.ddsi.notificaciones.models.entities.canales.mock;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class MockConnector {
  public void simularEnvio(Notificacion notificacion) {
    Destinatario destinatario = notificacion.getDestinatario();
    log.info("Envío simulado (mock) | canal={} destinatario={} mensaje={}",
      destinatario.getMedioContacto().getTipo(),
      destinatario.getAlias(),
      notificacion.getMensaje());
  }
}
