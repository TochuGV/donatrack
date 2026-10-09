package ar.edu.utn.frba.ddsi.frontend.backend.logistica.services;

import ar.edu.utn.frba.ddsi.common.dto.error.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.camion.CamionResponse;
import ar.edu.utn.frba.ddsi.frontend.common.WebApiCallerService;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.ruta.CambioEstadoRutaRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.ruta.MetricasRutasResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.ruta.RequestIdRutaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.ruta.RutaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.ruta.RutaViewDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.ruta.SolicitudRutaDTO;
import ar.edu.utn.frba.ddsi.frontend.common.mappers.RutaViewMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Collections;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RutaService {

  private final WebApiCallerService webApiCallerService;
  private final RutaViewMapper rutaViewMapper;

  @Value("${logistica.service.url}/rutas")
  private String backendUrl;

  public PageResponse<RutaResponse> findAll(Integer page, Integer size) {
    String url = UriComponentsBuilder.fromUriString(backendUrl)
        .queryParam("page", page)
        .queryParam("size", size)
        .toUriString();;
    return webApiCallerService.getPage(
        url, new ParameterizedTypeReference<PageResponse<RutaResponse>>() {});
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
    List<RequestIdRutaResponse> list = webApiCallerService.getList(backendUrl + "/requests", RequestIdRutaResponse.class);
    return list != null ? list : Collections.emptyList();
  }

  public PageResponse<RequestIdRutaResponse> findAllRequestPendientes(Integer page, Integer size) {
    String url = UriComponentsBuilder.fromUriString(backendUrl + "/requests?pendiente=true")
        .queryParam("page", page)
        .queryParam("size", size)
        .toUriString();;
    return webApiCallerService.getPage(
        url, new ParameterizedTypeReference<PageResponse<RequestIdRutaResponse>>() {});
  }

  public List<RequestIdRutaResponse> pollingManualAll() {
    RequestIdRutaResponse[] response = webApiCallerService.postNoBody(backendUrl + "/requests", RequestIdRutaResponse[].class);
    return response == null ? List.of() : List.of(response);
  }

  public RequestIdRutaResponse pollingManualById(String requestId) {
    return webApiCallerService.postNoBody(backendUrl + "/requests/" + requestId, RequestIdRutaResponse.class);
  }

  public MetricasRutasResponse obtenerMetricasRutas() {
    MetricasRutasResponse metricas = webApiCallerService.get(backendUrl + "/metricas", MetricasRutasResponse.class);
    return metricas != null ? metricas : new MetricasRutasResponse(0, 0, 0, 0);
  }

  public List<RutaViewDTO> listarRutasView(List<RutaResponse> rutas) {
    return rutaViewMapper.toViewList(rutas);
  }

  public List<SolicitudRutaDTO> listarSolicitudesPendientesView(List<RequestIdRutaResponse> requests) {
    return rutaViewMapper.toSolicitudViewList(requests);
  }
}
