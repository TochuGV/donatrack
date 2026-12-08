package ar.edu.utn.frba.ddsi.autenticacion.dto.usuario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsuarioContraseniaUpdateRequest(
  @NotBlank
  String contraseniaActual,

  @NotBlank
  @Size(min = 8, max = 100)
  String contraseniaNueva
) {
}
