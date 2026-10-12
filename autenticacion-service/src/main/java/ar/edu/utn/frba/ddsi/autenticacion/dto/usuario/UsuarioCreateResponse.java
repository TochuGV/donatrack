package ar.edu.utn.frba.ddsi.autenticacion.dto.usuario;

public record UsuarioCreateResponse(
  Long id,
  String nombre,
  String contrasenia
) {
}
