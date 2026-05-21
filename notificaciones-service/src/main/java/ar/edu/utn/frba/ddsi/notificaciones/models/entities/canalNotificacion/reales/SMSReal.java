package ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.reales;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.CanalNotificacion;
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
  public void contactar(Notificacion notificacion) {
    try {
      PhoneNumber to = new PhoneNumber(notificacion.getDestinatario().getMedioContacto().getValor());
      PhoneNumber from = new PhoneNumber(numeroOrigen);

      Message message = Message.creator(to, from, notificacion.getMensaje()).create();

      if (message.getSid() != null) {
        notificacion.marcarComoCompletada();
      } else {
        notificacion.marcarComoFallida("Error desconocido al encolar el SMS en Twilio.");
      }

    } catch (ApiException e) {// TODO: posiblemente esto cambie, nose como vamos a terminar manejando los errores
      notificacion.marcarComoFallida("Error en la API de Twilio: " + e.getMessage());
    } catch (Exception e) {// TODO: posiblemente esto cambie, nose como vamos a terminar manejando los errores
      notificacion.marcarComoFallida("Excepción inesperada: " + e.getMessage());
    }
  }
}