package ar.edu.utn.frba.ddsi.incentivos.models.repositories;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.ranking.RankingMensual;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RankingRepository extends JpaRepository<RankingMensual, Long> {
  @Query("SELECT r FROM RankingMensual r WHERE YEAR(r.fecha) = :anio AND MONTH(r.fecha) = :mes")
  Optional<RankingMensual> findByAnioYMes(@Param("anio") Integer anio, @Param("mes") Integer mes);
}
