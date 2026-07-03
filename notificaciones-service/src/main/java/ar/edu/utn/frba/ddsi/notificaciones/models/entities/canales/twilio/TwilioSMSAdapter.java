package ar.edu.utn.frba.ddsi.notificaciones.models.entities.canales.twilio;

import ar.edu.utn.frba.ddsi.notificaciones.config.TwilioProperties;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canales.ResultadoEnvio;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canales.adapters.SMSAdapter;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "notificaciones.proveedor.sms", havingValue = "twilio")
@RequiredArgsConstructor
public class TwilioSMSAdapter implements SMSAdapter {
  private final TwilioConnector adaptee;
  private final TwilioProperties properties;

  @Override
  public ResultadoEnvio enviarSMS(Notificacion notificacion) {
    try {
      String destino = notificacion.getDestinatario().getMedioContacto().getValor();
      String origen = properties.getPhoneNumberSms();
      String sid = adaptee.enviarMensaje(destino, origen, notificacion.getMensaje());
      return sid != null ? ResultadoEnvio.exito() : ResultadoEnvio.falla("Hubo un error al encolar el mensaje en Twilio");
    } catch (Exception e) {
      return ResultadoEnvio.falla(e.getMessage());
    }
  }
}
