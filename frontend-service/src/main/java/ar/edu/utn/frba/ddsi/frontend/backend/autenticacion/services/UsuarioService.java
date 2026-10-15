package ar.edu.utn.frba.ddsi.frontend.backend.autenticacion.services;

import ar.edu.utn.frba.ddsi.frontend.backend.autenticacion.dto.usuario.UsuarioCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.autenticacion.dto.usuario.UsuarioCreateResponse;
import ar.edu.utn.frba.ddsi.frontend.common.services.internal.WebApiCallerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioService {
  private final WebApiCallerService webApiCallerService;
  @Value("${auth.service.url}/usuarios")
  private String backendUrl;

  public void checkIfExists(UsuarioCreateRequest request) {
    webApiCallerService.post(backendUrl + "/validaciones", request, Void.class);
  }

  public UsuarioCreateResponse create(UsuarioCreateRequest request) {
    return webApiCallerService.post(backendUrl, request, UsuarioCreateResponse.class);
  }
}
