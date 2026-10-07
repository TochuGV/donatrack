package ar.edu.utn.frba.ddsi.autenticacion.dto;

public record TokenResponse(
  String accessToken,
  String refreshToken
) {
}

// AuthResponse es idéntico, queda únicamente ese usándose a menos que se tenga que agregar algo nuevo.
