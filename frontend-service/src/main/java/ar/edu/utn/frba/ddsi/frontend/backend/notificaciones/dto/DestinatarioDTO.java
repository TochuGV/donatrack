package ar.edu.utn.frba.ddsi.frontend.backend.notificaciones.dto;

import jakarta.validation.constraints.Pattern;

public record DestinatarioDTO(
  @Pattern(regexp = "^(DONANTE_HUMANO|DONANTE_JURIDICO|ENTIDAD_BENEFICIARIA|ADMINISTRADOR)$")
  String tipoDestinatario,
  Long id,
  String alias,
  MedioContactoDTO medioContacto
) {}
