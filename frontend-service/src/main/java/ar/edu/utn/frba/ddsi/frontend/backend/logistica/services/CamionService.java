package ar.edu.utn.frba.ddsi.frontend.backend.logistica.services;

import ar.edu.utn.frba.ddsi.frontend.common.WebApiCallerService;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.camion.CamionRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.camion.CamionResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.camion.CamionUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CamionService {
  private final WebApiCallerService webApiCallerService;
  @Value("${logistica.service.url}/camiones")
  private String backendUrl;

  public List<CamionResponse> findAll() {
    return webApiCallerService.getList(backendUrl, CamionResponse.class);
  }
  
  public CamionResponse findById(String id) {
    return webApiCallerService.get(backendUrl + "/" + id, CamionResponse.class);
  }
  
  public CamionResponse create(CamionRequest request) {
    return webApiCallerService.post(backendUrl, request, CamionResponse.class);
  }
  
  public CamionResponse update(String id, CamionUpdateRequest request) {
    return webApiCallerService.patch(backendUrl + "/" + id, request, CamionResponse.class);
  }
  
  public void delete(String id) {
    webApiCallerService.delete(backendUrl + "/" + id);
  }

}
