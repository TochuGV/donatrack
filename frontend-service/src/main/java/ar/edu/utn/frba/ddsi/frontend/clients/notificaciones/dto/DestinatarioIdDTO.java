package ar.edu.utn.frba.ddsi.frontend.clients.notificaciones.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record DestinatarioIdDTO(
  @NotNull
  @NotBlank
  @Pattern(regexp = "^(DONANTE_HUMANO|DONANTE_JURIDICO|ENTIDAD_BENEFICIARIA|ADMINISTRADOR)$")
  String tipoDestinatario,
  @NotNull
  Long id
) {}
