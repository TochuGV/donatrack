package ar.edu.utn.frba.ddsi.frontend.backend.notificaciones.dto;

import jakarta.validation.constraints.Pattern;
import java.time.LocalDateTime;

public record RegistroEstadoNotificacionDTO(
  Long id,
  @Pattern(regexp = "^(PENDIENTE|COMPLETADA|FALLIDA)$")
  String estado,
  LocalDateTime fechaInicio,
  LocalDateTime fechaFin,
  String motivo
) {}
