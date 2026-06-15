package ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.sendgrid;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.CanalNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.ResultadoEnvio;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "notificaciones.proveedor.correo", havingValue = "sendgrid")
@RequiredArgsConstructor
public class SendGridCorreoAdapter implements CanalNotificacion {
  private final SendGridConnector adaptee;

  @Override
  public ResultadoEnvio contactar(Notificacion notificacion) {
    try {
      String destino = notificacion.getDestinatario().getMedioContacto().getValor();
      String mensaje = notificacion.getMensaje();

      return adaptee.enviarCorreoElectronico(destino, mensaje)
        ? ResultadoEnvio.exito() // Revisar que hacer si 'status' mayor a 3xx.
        : ResultadoEnvio.falla("La API de SendGrid rechazó el envío");
    } catch (Exception e) {
      return ResultadoEnvio.falla(e.getMessage());
    }
  }

  @Override
  public TipoMedioContacto obtenerTipoMedioContacto() {
    return TipoMedioContacto.CORREO;
  }
}
