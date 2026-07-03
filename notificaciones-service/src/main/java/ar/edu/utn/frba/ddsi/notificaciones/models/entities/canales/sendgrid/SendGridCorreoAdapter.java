package ar.edu.utn.frba.ddsi.notificaciones.models.entities.canales.sendgrid;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canales.ResultadoEnvio;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canales.adapters.CorreoAdapter;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "notificaciones.proveedor.correo", havingValue = "sendgrid")
@RequiredArgsConstructor
public class SendGridCorreoAdapter implements CorreoAdapter {
  private final SendGridConnector adaptee;

  @Override
  public ResultadoEnvio enviarCorreo(Notificacion notificacion) {
    try {
      String destino = notificacion.getDestinatario().getMedioContacto().getValor();
      String mensaje = notificacion.getMensaje();

      return adaptee.enviarCorreo(destino, mensaje)
        ? ResultadoEnvio.exito() // Revisar que hacer si 'status' es mayor a 3xx.
        : ResultadoEnvio.falla("La API de SendGrid rechazó el envío");
    } catch (Exception e) {
      return ResultadoEnvio.falla(e.getMessage());
    }
  }
}
