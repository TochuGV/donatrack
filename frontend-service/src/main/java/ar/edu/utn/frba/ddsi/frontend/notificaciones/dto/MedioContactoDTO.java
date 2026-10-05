package ar.edu.utn.frba.ddsi.frontend.notificaciones.dto;

import jakarta.validation.constraints.Pattern;

public record MedioContactoDTO(
  @Pattern(regexp = "^(WHATSAPP|SMS|CORREO)$")
  String tipoMedioContacto,
  String valor
) {}
