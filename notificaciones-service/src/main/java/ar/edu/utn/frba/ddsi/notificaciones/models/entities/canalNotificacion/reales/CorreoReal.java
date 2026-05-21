package ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.reales;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.CanalNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import com.sendgrid.*;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import java.io.IOException;

public class CorreoReal implements CanalNotificacion {
  private final String apiKey = "TU_SENDGRID_API_KEY";         // TODO: mover al .env
  private final String emailOrigen = "no-reply@donatrack.com"; // TODO: mover al .env, ¿quiza?

  @Override
  public String contactar(Notificacion notificacion){
    try {
      Email from = new Email(emailOrigen);

      Email to = new Email(notificacion.getDestinatario().getMedioContacto().getValor());

      String asunto = "Nueva notificación - DonaTrack";
      Content content = new Content("text/plain", notificacion.getMensaje());

      Mail mail = new Mail(from, asunto, to, content);

      SendGrid sg = new SendGrid(apiKey);
      Request request = new Request();

      request.setMethod(Method.POST);
      request.setEndpoint("mail/send");
      request.setBody(mail.build());

      Response response = sg.api(request);

      if (response.getStatusCode() >= 200 && response.getStatusCode() < 300) {
        return null;
      } else {
        return "Error en la API de SendGrid. Status: " + response.getStatusCode();
      }
    } catch (IOException e) {
      return "Excepción al intentar contactar a la API: " + e.getMessage();
    }
  }
}
