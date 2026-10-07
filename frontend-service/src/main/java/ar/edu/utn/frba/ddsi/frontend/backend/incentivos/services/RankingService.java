package ar.edu.utn.frba.ddsi.frontend.backend.incentivos.services;

import ar.edu.utn.frba.ddsi.frontend.common.WebApiCallerService;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.ranking.RankingRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.ranking.RankingResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RankingService {
  private final WebApiCallerService webApiCallerService;
  @Value("${incentivos.service.url}/rankings")
  private String backendUrl;

  public List<RankingResponse> findAll() {
    return webApiCallerService.getList(backendUrl, RankingResponse.class);
  }

  public void create(RankingRequest request) {
    webApiCallerService.post(backendUrl, request, String.class);
  }
}
