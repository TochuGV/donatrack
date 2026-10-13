package ar.edu.utn.frba.ddsi.frontend.backend.autenticacion.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
public record RefreshRequest(
  @NotBlank(message = "El Refresh Token es obligatorio")
  String refreshToken
) {
}
