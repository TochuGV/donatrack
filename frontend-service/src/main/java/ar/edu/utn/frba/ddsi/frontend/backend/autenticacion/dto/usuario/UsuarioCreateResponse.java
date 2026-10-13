package ar.edu.utn.frba.ddsi.frontend.backend.autenticacion.dto.usuario;

public record UsuarioCreateResponse(
  Long id,
  String nombre,
  String contrasenia
) {
}
