package ar.edu.utn.frba.ddsi.incentivos.models.repositories;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.ranking.RankingMensual;
import java.util.List;

public interface RankingRepository {
  void save(RankingMensual rankingMensual);
  List<RankingMensual> findAll();
}
