package ar.edu.utn.frba.ddsi.autenticacion.services;

import ar.edu.utn.frba.ddsi.autenticacion.dto.usuario.UsuarioCreateRequest;
import ar.edu.utn.frba.ddsi.autenticacion.dto.usuario.UsuarioCreateResponse;

public interface UsuarioService {
  void checkIfExists(UsuarioCreateRequest request);
  UsuarioCreateResponse create(UsuarioCreateRequest request);
}
