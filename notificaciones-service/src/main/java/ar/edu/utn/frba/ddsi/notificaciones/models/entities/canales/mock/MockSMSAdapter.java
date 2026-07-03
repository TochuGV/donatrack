package ar.edu.utn.frba.ddsi.notificaciones.models.entities.canales.mock;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canales.ResultadoEnvio;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canales.adapters.SMSAdapter;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "notificaciones.proveedor.sms", havingValue = "mock", matchIfMissing = true)
@RequiredArgsConstructor
public class MockSMSAdapter implements SMSAdapter {
  private final MockConnector adaptee;

  @Override
  public ResultadoEnvio enviarSMS(Notificacion notificacion) {
    adaptee.simularEnvio(notificacion);
    return ResultadoEnvio.exito();
  }
}
