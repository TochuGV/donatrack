package ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.twilio;

import ar.edu.utn.frba.ddsi.notificaciones.config.TwilioProperties;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.CanalNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.ResultadoEnvio;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "notificaciones.proveedor.sms", havingValue = "twilio")
@RequiredArgsConstructor
public class TwilioSMSAdapter implements CanalNotificacion {
  private final TwilioConnector twilioConnector;
  private final TwilioProperties properties;

  @Override
  public ResultadoEnvio contactar(Notificacion notificacion) {
    try {
      String destino = notificacion.getDestinatario().getMedioContacto().getValor();
      String origen = properties.getPhoneNumberSms();
      String sid = twilioConnector.enviarMensaje(destino, origen, notificacion.getMensaje());
      return sid != null ? ResultadoEnvio.exito() : ResultadoEnvio.falla("Hubo un error al encolar el mensaje en Twilio");
    } catch (Exception e) {
      return ResultadoEnvio.falla(e.getMessage());
    }
  }

  @Override
  public TipoMedioContacto obtenerTipoMedioContacto() {
    return TipoMedioContacto.SMS;
  }
}
