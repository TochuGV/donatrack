package ar.edu.utn.frba.ddsi.autenticacion.dto.auth;

public record AuthResponse(
  String accessToken,
  String refreshToken
) {
}
