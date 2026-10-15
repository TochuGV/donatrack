package ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services;

import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaDonante.ImportacionResponse;
import ar.edu.utn.frba.ddsi.frontend.common.services.internal.WebApiCallerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ImportacionService {
  private final WebApiCallerService webApiCallerService;
  @Value("${donaciones.service.url}/importaciones")
  private String backendUrl;

  public ImportacionResponse importar(String filePath) {
    return webApiCallerService.post(backendUrl, filePath, ImportacionResponse.class);
  }
}

