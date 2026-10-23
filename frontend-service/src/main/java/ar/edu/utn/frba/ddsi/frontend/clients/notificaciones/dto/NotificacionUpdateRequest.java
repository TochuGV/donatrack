package ar.edu.utn.frba.ddsi.frontend.clients.notificaciones.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record NotificacionUpdateRequest(
  @NotBlank(message = "El estado no puede estar vacío")
  @Pattern(regexp = "^(LEIDA)$",
    message = "El estado enviado no es válido")
  String nuevoEstado
) {}
