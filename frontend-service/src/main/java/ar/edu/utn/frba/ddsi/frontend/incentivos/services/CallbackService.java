package ar.edu.utn.frba.ddsi.frontend.incentivos.services;

import ar.edu.utn.frba.ddsi.frontend.common.WebApiCallerService;
import ar.edu.utn.frba.ddsi.frontend.incentivos.dto.callback.CallbackRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

// Solo está este service por si el backend de incentivos no está accesible
// Es como si el front fuera un API Gateway
@Service
@RequiredArgsConstructor
public class CallbackService {
  private final WebApiCallerService webApiCallerService;
  @Value("${incentivos.service.url}/callbacks")
  private String backendUrl;

  public void loguearCallback(CallbackRequest callback) {
    webApiCallerService.post(backendUrl, callback, String.class);
  }
}
