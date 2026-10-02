package ar.edu.utn.frba.ddsi.autenticacion.dto;

public record LoginRequest(
  String username,
  String password
) {
}
