package ar.edu.utn.frba.ddsi.frontend.clients.incentivos.services;

import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.ranking.AnioRegistradoResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.ranking.PosicionRankingResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.WebApiCallerService;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.ranking.RankingRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.ranking.RankingResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

@Service
@RequiredArgsConstructor
public class RankingService {
  private final WebApiCallerService webApiCallerService;
  @Value("${incentivos.service.url}/rankings")
  private String backendUrl;

  public List<RankingResponse> findAll() {
    return webApiCallerService.getList(backendUrl, RankingResponse.class);
  }

  public RankingResponse findRankingByFecha(Integer anio, Integer mes, Integer page, Integer size) {
    String url = UriComponentsBuilder.fromUriString(backendUrl)
        .queryParam("anio", anio)
        .queryParam("mes", mes)
        .queryParam("page", page)
        .queryParam("size",size)
        .build().toUriString();

    return webApiCallerService.get(url, RankingResponse.class);
  }

  public void create(RankingRequest request) {
    webApiCallerService.post(backendUrl, request, String.class);
  }

  public PosicionRankingResponse findPosicionRankingMesAnterior(Long id, String tipoDonante) {
    String url = UriComponentsBuilder.fromUriString(backendUrl + "/" + id).queryParam("tipoDonante", tipoDonante).build().toUriString();
    try {
      return webApiCallerService.get(url, PosicionRankingResponse.class);
    } catch (RuntimeException e) {
      if (es404(e)) {
        return null;
      }
      throw e;
    }
  }

  public List<AnioRegistradoResponse> findAniosRegistrados(){
    return webApiCallerService.getList(backendUrl + "/registros", AnioRegistradoResponse.class);
  }

  private boolean es404(Throwable ex) {
    Throwable causa = ex;
    while (causa != null) {
      if (causa instanceof WebClientResponseException webEx && webEx.getStatusCode().value() == 404) {
        return true;
      }
      causa = causa.getCause();
    }
    return false;
  }
}
