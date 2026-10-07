package ar.edu.utn.frba.ddsi.frontend.backend.logistica.services;

import ar.edu.utn.frba.ddsi.frontend.common.WebApiCallerService;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.ruta.CambioEstadoRutaRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.ruta.RequestIdRutaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.ruta.RutaResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RutaService {
  private final WebApiCallerService webApiCallerService;
  @Value("${logistica.service.url}/rutas")
  private String backendUrl;

  
  public List<RutaResponse> findAll() {
    return webApiCallerService.getList(backendUrl, RutaResponse.class);
  }
  
  public RutaResponse findById(String id) {
    return webApiCallerService.get(backendUrl + "/" + id, RutaResponse.class);
  }

  public RutaResponse findByCamionId(String id) {
    String url = UriComponentsBuilder.fromUriString(backendUrl)
            .queryParam("camionId", id)
            .toUriString();
    return webApiCallerService.get(url, RutaResponse.class);
  }

  public RutaResponse update(String id, CambioEstadoRutaRequest request) {
    return webApiCallerService.patch(backendUrl + "/" + id, request, RutaResponse.class);
  }

  public List<RequestIdRutaResponse> findAllRequest() {
    return webApiCallerService.getList(backendUrl + "/requests", RequestIdRutaResponse.class);
  }

  public List<RequestIdRutaResponse> findAllRequestPendientes() {
    return webApiCallerService.getList(backendUrl + "/requests?pendiente=true", RequestIdRutaResponse.class);
  }

  public List<RequestIdRutaResponse> pollingManualAll(){
    RequestIdRutaResponse[] response = webApiCallerService.postNoBody(backendUrl + "/requests", RequestIdRutaResponse[].class);
    return response == null ? List.of() : List.of(response);
  }

  public RequestIdRutaResponse pollingManualById(String requestId){
    return webApiCallerService.postNoBody(backendUrl + "/requests/" + requestId, RequestIdRutaResponse.class);
  }
}
