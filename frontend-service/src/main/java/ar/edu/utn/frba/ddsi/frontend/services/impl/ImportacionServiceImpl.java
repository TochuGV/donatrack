package ar.edu.utn.frba.ddsi.frontend.services.impl;

import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.personaDonante.ImportacionResponse;
import ar.edu.utn.frba.ddsi.frontend.services.ImportacionService;
import ar.edu.utn.frba.ddsi.frontend.services.internal.WebApiCallerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ImportacionServiceImpl implements ImportacionService {
  private final WebApiCallerService webApiCallerService;
  @Value("${donaciones.service.url}/importaciones")
  private String backendUrl;

  @Override
  public ImportacionResponse importar(String filePath) {
    return webApiCallerService.post(backendUrl, filePath, ImportacionResponse.class);
  }
}

