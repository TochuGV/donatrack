package ar.edu.utn.frba.ddsi.incentivos.services;

import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.AnioRegistradoResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.PosicionRankingResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.RankingRequest;
import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.RankingResponse;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.TipoDonante;
import java.util.List;

public interface RankingService {
  List<RankingResponse> getAll();
  RankingResponse getByFecha(Integer anio, Integer mes);
  PosicionRankingResponse getPosicionRankingDelMes(Long id, TipoDonante tipoDonante);
  List<AnioRegistradoResponse> getFechasValidas();
  void crear(RankingRequest request);
}
