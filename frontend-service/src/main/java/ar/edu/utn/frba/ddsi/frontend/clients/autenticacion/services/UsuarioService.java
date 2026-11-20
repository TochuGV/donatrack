package ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.services;

import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.usuario.UsuarioContraseniaUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.usuario.UsuarioCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.usuario.UsuarioCreateResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.WebApiCallerService;
import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.usuario.UsuarioNombreUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioService {
  private final WebApiCallerService webApiCallerService;
  @Value("${autenticacion.service.url}/usuarios")
  private String backendUrl;

  public void checkIfExists(UsuarioCreateRequest request) {
    webApiCallerService.post(backendUrl + "/validaciones", request, Void.class);
  }

  public UsuarioCreateResponse create(UsuarioCreateRequest request) {
    return webApiCallerService.post(backendUrl, request, UsuarioCreateResponse.class);
  }

  public void cambiarNombre(UsuarioNombreUpdateRequest request) {
    webApiCallerService.patch(backendUrl + "/me/nombre", request, Void.class);
  }

  public void cambiarContrasenia(UsuarioContraseniaUpdateRequest request) {
    webApiCallerService.patch(backendUrl + "/me/contrasenia", request, Void.class);
  }
}
