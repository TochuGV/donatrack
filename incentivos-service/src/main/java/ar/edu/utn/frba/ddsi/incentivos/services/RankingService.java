package ar.edu.utn.frba.ddsi.incentivos.services;

import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.RankingDTO;
import java.util.List;

public interface RankingService {
  List<RankingDTO> getAll();
  void crear(RankingDTO request);
}
