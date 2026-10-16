package ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.usuario;

public record UsuarioCreateResponse(
  Long id,
  String nombre,
  String contrasenia
) {
}
