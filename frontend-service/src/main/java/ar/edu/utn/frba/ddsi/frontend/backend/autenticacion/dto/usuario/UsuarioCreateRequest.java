package ar.edu.utn.frba.ddsi.frontend.backend.autenticacion.dto.usuario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioCreateRequest(
  @NotBlank(message = "El nombre es obligatorio")
  @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
  String nombre,

  @NotNull(message = "El rol es obligatorio")
  RolDTO rol
) {
}
