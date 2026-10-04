package ar.edu.utn.frba.ddsi.frontend.dto;

public record AuthResponse(
    String accessToken,
    String refreshToken
) {
}
