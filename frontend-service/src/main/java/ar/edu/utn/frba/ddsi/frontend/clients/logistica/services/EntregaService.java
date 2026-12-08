package ar.edu.utn.frba.ddsi.frontend.clients.logistica.services;

import ar.edu.utn.frba.ddsi.common.dto.pageable.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.WebApiCallerService;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.entrega.CambioEstadoEntregaRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.entrega.EntregaResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EntregaService {
  private final WebApiCallerService webApiCallerService;
  @Value("${logistica.service.url}/entregas")
  private String backendUrl;


  
  public List<EntregaResponse> findAll() {
    return webApiCallerService.getList(backendUrl, EntregaResponse.class);
  }

  public PageResponse<EntregaResponse> findAllPaginadas(Long entidadId, List<String> estados, Integer page, Integer size) {
    UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(backendUrl + "/paginadas");
    if (entidadId != null) builder.queryParam("entidadId", entidadId);
    if (estados != null && !estados.isEmpty()) builder.queryParam("estados", estados);
    String url = builder
        .queryParam("page", page)
        .queryParam("size", size)
        .toUriString();
    return webApiCallerService.getPage(
        url, new ParameterizedTypeReference<PageResponse<EntregaResponse>>() {});
  }


  public EntregaResponse findById(String id) {
    return webApiCallerService.get(backendUrl + "/" + id, EntregaResponse.class);
  }

  public EntregaResponse update(String id, CambioEstadoEntregaRequest request) {
    return webApiCallerService.patch(backendUrl + "/" + id, request, EntregaResponse.class);
  }

  
  public void delete(String id) {
    webApiCallerService.delete(backendUrl + "/" + id);
  }

}