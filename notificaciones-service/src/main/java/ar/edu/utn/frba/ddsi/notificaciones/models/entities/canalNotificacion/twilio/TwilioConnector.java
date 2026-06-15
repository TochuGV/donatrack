package ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.twilio;

import ar.edu.utn.frba.ddsi.notificaciones.config.TwilioProperties;
import com.twilio.Twilio;
import com.twilio.exception.ApiException;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import org.springframework.stereotype.Component;

@Component
public class TwilioConnector {
  public TwilioConnector(TwilioProperties properties) {
    Twilio.init(properties.getAccountSid(), properties.getAuthToken());
  }

  public String enviarMensaje(String destino, String origen, String mensaje) {
    try {
      Message message = Message.creator(
        new PhoneNumber(destino),
        new PhoneNumber(origen),
        mensaje
      ).create();
      return message.getSid();
    } catch (ApiException e) {
      throw new RuntimeException("Hubo un error en la API de Twilio: " + e.getMessage());
    }
  }
}
