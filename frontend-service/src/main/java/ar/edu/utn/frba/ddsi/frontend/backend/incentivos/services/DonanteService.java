package ar.edu.utn.frba.ddsi.frontend.backend.incentivos.services;

import ar.edu.utn.frba.ddsi.common.dto.error.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.frontend.common.WebApiCallerService;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.donante.DonanteResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.donante.ImagenDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.donante.InsigniaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.donante.MetricasDonanteResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.donante.MisionCompletadaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.enums.TipoDonante;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DonanteService {
  private final WebApiCallerService webApiCallerService;
  @Value("${incentivos.service.url}/donantes")
  private String backendUrl;

  public List<DonanteResponse> findAll() {
    return webApiCallerService.getList(backendUrl, DonanteResponse.class);
  }

  public MetricasDonanteResponse findMetricas(Long id, TipoDonante tipoDonante) {
    String url = UriComponentsBuilder.fromUriString(backendUrl + "/" + id + "/metricas")
        .queryParam("tipoDonante", tipoDonante)
        .toUriString();
    return webApiCallerService.get(url, MetricasDonanteResponse.class);
  }

  public PageResponse<MisionCompletadaResponse> findMisionesCompletadas(Long id, TipoDonante tipoDonante, Integer page, Integer size) {
    String url = UriComponentsBuilder.fromUriString(backendUrl + "/" + id + "/misiones")
        .queryParam("tipoDonante", tipoDonante)
        .queryParam("page", page)
        .queryParam("size", size)
        .toUriString();

    return webApiCallerService.getPage(url, new ParameterizedTypeReference<PageResponse<MisionCompletadaResponse>>() {});
  }

  public List<InsigniaResponse> findInsignias(Long id, TipoDonante tipoDonante) {
    String url = UriComponentsBuilder.fromUriString(backendUrl + "/" + id + "/insignias")
        .queryParam("tipoDonante", tipoDonante)
        .toUriString();
    return webApiCallerService.getList(url, InsigniaResponse.class);
  }

  public void updateImagenMision(Long id, TipoDonante tipoDonante, Integer nroMision, ImagenDTO request) {
    String url = UriComponentsBuilder.fromUriString(backendUrl + "/" + id + "/insignias/" + nroMision)
        .queryParam("tipoDonante", tipoDonante)
        .toUriString();
    webApiCallerService.patch(url, request, String.class);
  }
}