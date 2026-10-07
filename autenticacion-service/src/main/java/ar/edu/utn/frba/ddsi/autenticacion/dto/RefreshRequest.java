package ar.edu.utn.frba.ddsi.autenticacion.dto;

import jakarta.validation.constraints.NotBlank;

public record RefreshRequest(
  @NotBlank(message = "El Refresh Token es obligatorio")
  String refreshToken
) {
}
