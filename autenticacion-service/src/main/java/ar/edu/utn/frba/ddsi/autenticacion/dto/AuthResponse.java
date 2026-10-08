package ar.edu.utn.frba.ddsi.autenticacion.dto;

public record AuthResponse(
  String accessToken,
  String refreshToken
) {
}
