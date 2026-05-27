package ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.CanalNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.TipoMedioContacto;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class Notificador {
  private final CanalNotificacion canalWhatsApp;
  private final CanalNotificacion canalCorreo;
  private final CanalNotificacion canalSMS;

  public Notificador(CanalNotificacion canalWhatsApp, CanalNotificacion canalCorreo, CanalNotificacion canalSMS) {
    this.canalWhatsApp = canalWhatsApp;
    this.canalCorreo = canalCorreo;
    this.canalSMS = canalSMS;
  }

  public Notificacion enviarNotificacion(Destinatario destinatario, String mensaje) {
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

    return notificacion;
  }

  public List<Notificacion> enviarNotificaciones(List<Destinatario> destinatarios, String mensaje) {
    List<Notificacion> resultados = new ArrayList<>();

    if (destinatarios == null || destinatarios.isEmpty()) return resultados;

    for (Destinatario destinatario : destinatarios) {
      Notificacion resultado = this.enviarNotificacion(destinatario, mensaje);
      resultados.add(resultado);
    }

    return resultados;
  }

  private CanalNotificacion obtenerCanalNotificacion(TipoMedioContacto tipo) {
    return switch (tipo) {
      case WHATSAPP -> this.canalWhatsApp;
      case CORREO -> this.canalCorreo;
      case SMS -> this.canalSMS;
      default -> throw new IllegalArgumentException("Tipo de medio de contacto desconocido: " + tipo);
    };
  }
}