package ar.edu.utn.frba.ddsi.frontend.clients.notificaciones.dto;

import jakarta.validation.constraints.Pattern;
import java.time.LocalDateTime;

public record RegistroEstadoNotificacionDTO(
  Long id,
  @Pattern(regexp = "^(PENDIENTE|ENVIADA|FALLIDA|LEIDA)$")
  String estado,
  LocalDateTime fechaInicio,
  LocalDateTime fechaFin,
  String motivo
) {}
