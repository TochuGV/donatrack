package ar.edu.utn.frba.ddsi.frontend.clients.notificaciones.dto;

import jakarta.validation.constraints.Pattern;

public record MedioContactoDTO(
  @Pattern(regexp = "^(WHATSAPP|SMS|CORREO)$")
  String tipoMedioContacto,
  String valor
) {}
