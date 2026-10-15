package ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services;

import ar.edu.utn.frba.ddsi.common.dto.error.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.necesidad.NecesidadCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.necesidad.NecesidadUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.common.services.internal.WebApiCallerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

@Service
@RequiredArgsConstructor
public class NecesidadService {
  private final WebApiCallerService webApiCallerService;
  @Value("${donaciones.service.url}/necesidades")
  private String backendUrl;

  public PageResponse<NecesidadResponse> findAll(Integer page, Integer size) {
    String url = UriComponentsBuilder.fromUriString(backendUrl)
        .queryParam("page", page)
        .queryParam("size", size)
        .build().toUriString();

    return webApiCallerService.getPage(url, new ParameterizedTypeReference<PageResponse<NecesidadResponse>>() {});
  }

  public NecesidadResponse findById(Long id) {
    return webApiCallerService.get(backendUrl + "/" + id, NecesidadResponse.class);
  }

  public NecesidadResponse create(NecesidadCreateRequest request) {
    return webApiCallerService.post(backendUrl, request, NecesidadResponse.class);
  }

  public NecesidadResponse update(Long id, NecesidadUpdateRequest request) {
    return webApiCallerService.put(backendUrl + "/" + id, request, NecesidadResponse.class);
  }

  public void delete(Long id) {
    webApiCallerService.delete(backendUrl + "/" + id);
  }
}
