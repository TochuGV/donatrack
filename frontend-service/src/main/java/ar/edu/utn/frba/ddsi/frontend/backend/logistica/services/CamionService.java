package ar.edu.utn.frba.ddsi.frontend.backend.logistica.services;

import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.camion.CamionRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.camion.CamionResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.camion.CamionUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.camion.MetricasCamionesResponse;
import ar.edu.utn.frba.ddsi.frontend.common.WebApiCallerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CamionService {

  private final WebApiCallerService webApiCallerService;

  @Value("${logistica.service.url}/camiones")
  private String backendUrl;

  public List<CamionResponse> findAll() {
    List<CamionResponse> list = webApiCallerService.getList(backendUrl, CamionResponse.class);
    return list != null ? list : Collections.emptyList();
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

  public MetricasCamionesResponse obtenerMetricas() {
    return webApiCallerService.get(backendUrl + "/metricas", MetricasCamionesResponse.class);
  }
}
