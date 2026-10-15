package ar.edu.utn.frba.ddsi.frontend.backend.logistica.services;

import ar.edu.utn.frba.ddsi.common.dto.error.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.common.services.internal.WebApiCallerService;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.camion.CamionRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.camion.CamionResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.camion.CamionUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.camion.MetricasCamionesResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

@Slf4j
@Service
@RequiredArgsConstructor
public class CamionService {

  private final WebApiCallerService webApiCallerService;

  @Value("${logistica.service.url}/camiones")
  private String backendUrl;

  public PageResponse<CamionResponse> findAll(Integer page, Integer size) {
    String url = UriComponentsBuilder.fromUriString(backendUrl)
        .queryParam("page", page)
        .queryParam("size", size)
        .toUriString();;
    return webApiCallerService.getPage(
        url, new ParameterizedTypeReference<PageResponse<CamionResponse>>() {});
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
