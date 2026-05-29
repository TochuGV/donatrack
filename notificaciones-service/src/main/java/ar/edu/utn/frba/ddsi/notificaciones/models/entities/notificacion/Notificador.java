package ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.CanalNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion.ResultadoEnvio;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.TipoMedioContacto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class Notificador {
  private final CanalNotificacion canalWhatsApp;
  private final CanalNotificacion canalCorreo;
  private final CanalNotificacion canalSMS;

  public Notificacion enviarNotificacion(Destinatario destinatario, String mensaje) {
    Notificacion notificacion = new Notificacion(destinatario, mensaje);

    try {
      CanalNotificacion canal = obtenerCanalNotificacion(destinatario.getMedioContacto().getTipo());
      ResultadoEnvio resultado = canal.contactar(notificacion);
      procesarResultado(notificacion, resultado);
    } catch (Exception error) {
      notificacion.marcarComoFallida("Hubo un error interno inesperado: " + error.getMessage());
      System.err.println("Hubo un error interno al notificar: " + error.getMessage());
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

  private void procesarResultado(Notificacion notificacion, ResultadoEnvio resultado) {
    if (resultado.exitoso()) {
      notificacion.marcarComoCompletada();
    } else {
      notificacion.marcarComoFallida(resultado.motivoFalla());
    }
  }
}