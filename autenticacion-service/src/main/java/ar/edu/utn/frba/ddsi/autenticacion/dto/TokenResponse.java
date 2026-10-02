package ar.edu.utn.frba.ddsi.autenticacion.dto;

public record TokenResponse(
  String accessToken,
  String refreshToken
) {
}
