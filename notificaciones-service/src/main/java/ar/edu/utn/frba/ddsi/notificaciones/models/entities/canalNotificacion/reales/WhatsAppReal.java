package ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.reales;

import ar.edu.utn.frba.ddsi.notificaciones.config.TwilioProperties;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.CanalNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.ResultadoEnvio;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import com.twilio.Twilio;
import com.twilio.exception.ApiException;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;

public class WhatsAppReal implements CanalNotificacion {
  private final TwilioProperties twilioProperties;

  public WhatsAppReal(TwilioProperties twilioProperties) {
    this.twilioProperties = twilioProperties;
    Twilio.init(twilioProperties.getAccountSid(), twilioProperties.getAuthToken());
  }

  @Override
  public ResultadoEnvio contactar(Notificacion notificacion) {
    try {
      PhoneNumber to = new PhoneNumber("whatsapp:" + notificacion.getDestinatario().getMedioContacto().getValor());
      PhoneNumber from = new PhoneNumber("whatsapp:" + twilioProperties.getPhoneNumberWhatsapp());
      Message message = Message.creator(to, from, notificacion.getMensaje()).create();

      if (message.getSid() != null) {
        return ResultadoEnvio.exito();
      } else {
        return ResultadoEnvio.falla("Error desconocido al encolar el mensaje en Twilio.");
      }

    } catch (ApiException e) {
      return ResultadoEnvio.falla("Error en la API de Twilio: " + e.getMessage());
    } catch (Exception e) {
      return ResultadoEnvio.falla("Excepción inesperada: " + e.getMessage());
    }
  }
}
