package ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.mocks.CorreoMock;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.mocks.SMSMock;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.mocks.WhatsappMock;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.reales.CorreoReal;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.CanalNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.reales.SMSReal;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.reales.WhatsappReal;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.TipoMedioContacto;
import lombok.Setter;

public class Notificador {
  @Setter
  private boolean testing = false;

  public void enviarNotificacion(Destinatario destinatario, String mensaje) {
    Notificacion notificacion = new Notificacion(destinatario, mensaje);

    try {
      CanalNotificacion canalNotificacion = obtenerCanalNotificacion(destinatario.getMedioContacto().getTipo());
      String motivoFalla = canalNotificacion.contactar(notificacion);

      if (motivoFalla == null) {
        notificacion.marcarComoCompletada();
      } else {
        notificacion.marcarComoFallida(motivoFalla);
      }

    } catch (Exception error) {
      notificacion.marcarComoFallida("Error interno inesperado: " + error.getMessage());
      System.err.println("Error interno al notificar: " + error.getMessage());
    }
  }
  // TODO: luego la notificacion se deberia guardar para que perdure en el tiempo

  private CanalNotificacion obtenerCanalNotificacion(TipoMedioContacto tipo) {
    if (!testing) {
      return switch (tipo) {
        case CORREO -> new CorreoReal();
        case WHATSAPP -> new WhatsappReal();
        case SMS -> new SMSReal();
      };
    } else {
      return switch (tipo) {
        case CORREO -> new CorreoMock();
        case WHATSAPP -> new WhatsappMock();
        case SMS -> new SMSMock();
      };
    }
  }
}

