package ar.edu.utn.frba.ddsi.autenticacion.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
  @NotBlank(message = "El nombre es obligatorio")
  String username,

  @NotBlank(message = "La contraseña es obligatoria")
  String password
) {
}
