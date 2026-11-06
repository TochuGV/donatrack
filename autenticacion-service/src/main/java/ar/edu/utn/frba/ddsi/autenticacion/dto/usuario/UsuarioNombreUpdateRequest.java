package ar.edu.utn.frba.ddsi.autenticacion.dto.usuario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsuarioNombreUpdateRequest(
  @NotBlank
  @Size(max = 50)
  String nombre,

  @NotBlank
  String contraseniaActual
) {
}
