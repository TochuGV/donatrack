package ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.reales;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.CanalNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.ResultadoEnvio;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import com.twilio.Twilio;
import com.twilio.exception.ApiException;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

public class SMSReal implements CanalNotificacion {
  private final String accountSid = "TU_ACCOUNT_SID";   // TODO: mover al .env
  private final String authToken = "TU_AUTH_TOKEN";     // TODO: mover al .env
  private final String numeroOrigen = "+14155238886";    // TODO: mover al .env, ¿quiza?

  public SMSReal() {
    Twilio.init(accountSid, authToken);
  }

  @Override
  public ResultadoEnvio contactar(Notificacion notificacion) {
    try {
      PhoneNumber to = new PhoneNumber(notificacion.getDestinatario().getMedioContacto().getValor());
      PhoneNumber from = new PhoneNumber(numeroOrigen);
      Message message = Message.creator(to, from, notificacion.getMensaje()).create();

      if (message.getSid() != null) {
        return ResultadoEnvio.exito();
      } else {
        return ResultadoEnvio.falla("Hubo un error desconocido al encolar el SMS en Twilio.");
      }

    } catch (ApiException e) {
      return ResultadoEnvio.falla("Hubo un error en la API de Twilio: " + e.getMessage());
    } catch (Exception e) {
      return ResultadoEnvio.falla("Hubo una excepción inesperada: " + e.getMessage());
    }
  }
}
