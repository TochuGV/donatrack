package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services;

import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaDonante.ImportacionResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.WebApiCallerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ImportacionService {
  private final WebApiCallerService webApiCallerService;
  @Value("${donaciones.service.url}/importaciones")
  private String backendUrl;

  public ImportacionResponse importar(MultipartFile archivo) {
    return webApiCallerService.postMultipart(backendUrl, archivo, "archivo", ImportacionResponse.class);
  }

  public List<ImportacionResponse> obtenerTodas() {
    return webApiCallerService.getList(backendUrl, ImportacionResponse.class);
  }
}
