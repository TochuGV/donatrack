package ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.sendgrid;

import ar.edu.utn.frba.ddsi.notificaciones.config.SendGridProperties;
import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.Response;
import com.sendgrid.SendGrid;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SendGridConnector {
  private final SendGridProperties properties;

  public boolean enviarCorreoElectronico(String destino, String mensaje) {
    try {
      Email from = new Email(properties.getEmailOrigen());
      Email to = new Email(destino);

      String asunto = "Nueva notificación - DonaTrack";
      Content content = new Content("text/plain", mensaje);
      Mail mail = new Mail(from, asunto, to, content);
      SendGrid sg = new SendGrid(properties.getApiKey());

      Request request = new Request();
      request.setMethod(Method.POST);
      request.setEndpoint("mail/send");
      request.setBody(mail.build());

      Response response = sg.api(request);

      return response.getStatusCode() >= 200 && response.getStatusCode() < 300;
    } catch (Exception e) {
      throw new RuntimeException("Hubo un error en la API de SendGrid: " + e.getMessage());
    }
  }
}
