package ar.edu.utn.frba.ddsi.incentivos.models.repositories.inmemory;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.ranking.RankingMensual;
import ar.edu.utn.frba.ddsi.incentivos.models.repositories.RankingRepository;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;

@Repository
public class InMemoryRankingRepository implements RankingRepository {
  private final List<RankingMensual> rankingsMensuales = new ArrayList<>();

  @Override
  public void save(RankingMensual rankingMensual) {
    this.rankingsMensuales.add(rankingMensual);
  }

  @Override
  public List<RankingMensual> findAll() {
    return new ArrayList<>(rankingsMensuales);
  }
}
