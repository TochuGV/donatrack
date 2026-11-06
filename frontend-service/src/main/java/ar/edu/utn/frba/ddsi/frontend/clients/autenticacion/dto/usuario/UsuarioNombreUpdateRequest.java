package ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.usuario;

public record UsuarioNombreUpdateRequest(
  String nombre,
  String contraseniaActual
) {
}
