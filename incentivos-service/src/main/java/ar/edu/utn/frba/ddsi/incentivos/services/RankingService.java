package ar.edu.utn.frba.ddsi.incentivos.services;

import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.RankingRequest;
import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.RankingResponse;
import java.util.List;

public interface RankingService {
  List<RankingResponse> getAll();
  void crear(RankingRequest request);
}
