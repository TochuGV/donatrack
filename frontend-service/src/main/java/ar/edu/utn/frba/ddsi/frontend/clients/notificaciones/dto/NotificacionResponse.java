package ar.edu.utn.frba.ddsi.frontend.clients.notificaciones.dto;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public record NotificacionResponse(
  Long id,
  DestinatarioDTO destinatario,
  String mensaje,
  LocalDate fechaCreacion,
  List<RegistroEstadoNotificacionDTO> historialEstadosNotificacion
) {
  private static final DateTimeFormatter FORMATTER_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
  private static final DateTimeFormatter FORMATTER_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

  public String getEstadoActual() {
    if (historialEstadosNotificacion == null || historialEstadosNotificacion.isEmpty()) {
      return "PENDIENTE";
    }
    // El último estado del historial representa el estado actual
    return historialEstadosNotificacion.get(historialEstadosNotificacion.size() - 1).estado();
  }

  public boolean isEnviada() {
    return "ENVIADA".equalsIgnoreCase(getEstadoActual());
  }

  public boolean isLeida() {
    return "LEIDA".equalsIgnoreCase(getEstadoActual());
  }

  public String getFechaFormateada() {
    if (historialEstadosNotificacion != null && !historialEstadosNotificacion.isEmpty()) {
      var ultimo = historialEstadosNotificacion.get(historialEstadosNotificacion.size() - 1);
      if (ultimo.fechaInicio() != null) {
        return ultimo.fechaInicio().format(FORMATTER_FECHA_HORA);
      }
    }
    return fechaCreacion != null ? fechaCreacion.format(FORMATTER_FECHA) : "";
  }
}
