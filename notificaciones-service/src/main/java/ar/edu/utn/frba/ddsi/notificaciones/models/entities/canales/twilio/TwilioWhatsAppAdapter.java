package ar.edu.utn.frba.ddsi.notificaciones.models.entities.canales.twilio;

import ar.edu.utn.frba.ddsi.notificaciones.config.TwilioProperties;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canales.ResultadoEnvio;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canales.adapters.WhatsAppAdapter;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "notificaciones.proveedor.whatsapp", havingValue = "twilio")
@RequiredArgsConstructor
public class TwilioWhatsAppAdapter implements WhatsAppAdapter {
  private final TwilioConnector adaptee;
  private final TwilioProperties properties;

  @Override
  public ResultadoEnvio enviarWhatsApp(Notificacion notificacion) {
    try {
      String destino = "whatsapp:" + notificacion.getDestinatario().getMedioContacto().getValor();
      String origen = "whatsapp:" + properties.getPhoneNumberWhatsapp();
      String sid = adaptee.enviarMensaje(destino, origen, notificacion.getMensaje());
      return sid != null ? ResultadoEnvio.exito() : ResultadoEnvio.falla("Hubo un error al encolar el mensaje en Twilio");
    } catch (Exception e) {
      return ResultadoEnvio.falla(e.getMessage());
    }
  }
}
