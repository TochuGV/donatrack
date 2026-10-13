package ar.edu.utn.frba.ddsi.frontend.backend.autenticacion.dto.auth;

import lombok.Builder;

@Builder
public record AuthResponse(
    String accessToken,
    String refreshToken
) {
}
