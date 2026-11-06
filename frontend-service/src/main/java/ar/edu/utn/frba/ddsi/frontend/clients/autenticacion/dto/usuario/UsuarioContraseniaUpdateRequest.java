package ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.usuario;

public record UsuarioContraseniaUpdateRequest(
  String contraseniaActual,
  String contraseniaNueva
) {
}
