package ar.edu.utn.frba.ddsi.incentivos.services;

import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.RankingRequestDTO;

public interface RankingService {
  void crearRankingMensual(RankingRequestDTO request);
}
