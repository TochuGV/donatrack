package ar.edu.utn.frba.ddsi.autenticacion.services;

import ar.edu.utn.frba.ddsi.autenticacion.dto.usuario.UsuarioContraseniaUpdateRequest;
import ar.edu.utn.frba.ddsi.autenticacion.dto.usuario.UsuarioCreateRequest;
import ar.edu.utn.frba.ddsi.autenticacion.dto.usuario.UsuarioCreateResponse;
import ar.edu.utn.frba.ddsi.autenticacion.dto.usuario.UsuarioNombreUpdateRequest;

public interface UsuarioService {
  void checkIfExists(UsuarioCreateRequest request);
  UsuarioCreateResponse create(UsuarioCreateRequest request);
  void cambiarNombre(Long usuarioId, UsuarioNombreUpdateRequest request);
  void cambiarContrasenia(Long usuarioId, UsuarioContraseniaUpdateRequest request);
}
