package ar.edu.utn.frba.ddsi.frontend.clients.notificaciones.dto;

import java.time.LocalDate;
import java.util.List;

public record NotificacionResponse(
  Long id,
  DestinatarioDTO destinatario,
  String mensaje,
  LocalDate fechaCreacion,
  List<RegistroEstadoNotificacionDTO> historialEstadosNotificacion
) {}
