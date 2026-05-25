package ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.reales;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.CanalNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import com.twilio.Twilio;
import com.twilio.exception.ApiException;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

public class WhatsappReal implements CanalNotificacion {
  private final String accountSid = "TU_ACCOUNT_SID";          // TODO: mover al .env
  private final String authToken = "TU_AUTH_TOKEN";            // TODO: mover al .env
  private final String numeroOrigen = "whatsapp:+14155238886"; // TODO: mover al .env, ¿quiza?

  public WhatsappReal() {
    Twilio.init(accountSid, authToken);
  }

  @Override
  public String contactar(Notificacion notificacion) {
    try {
      PhoneNumber to = new PhoneNumber("whatsapp:" + notificacion.getDestinatario().getMedioContacto().getValor());
      PhoneNumber from = new PhoneNumber(numeroOrigen);
      Message message = Message.creator(to, from, notificacion.getMensaje()).create();

      if (message.getSid() != null) {
        return null;
      } else {
        return "Error desconocido al encolar el WhatsApp en Twilio.";
      }
    } catch (ApiException e) {
      return "Error en la API de Twilio: " + e.getMessage();
    } catch (Exception e) {
      return "Excepción inesperada: " + e.getMessage();
    }
  }
}
