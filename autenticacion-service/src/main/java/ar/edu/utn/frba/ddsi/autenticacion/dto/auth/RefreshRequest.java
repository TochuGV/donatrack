package ar.edu.utn.frba.ddsi.autenticacion.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record RefreshRequest(
  @NotBlank(message = "El Refresh Token es obligatorio")
  String refreshToken
) {
}
