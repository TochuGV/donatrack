package ar.edu.utn.frba.ddsi.incentivos.models.repositories;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.ranking.PosicionRanking;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.ranking.RankingMensual;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RankingRepository extends JpaRepository<RankingMensual, Long> {
  @Query("SELECT r FROM RankingMensual r WHERE YEAR(r.fecha) = :anio AND MONTH(r.fecha) = :mes")
  Optional<RankingMensual> findByAnioYMes(@Param("anio") Integer anio, @Param("mes") Integer mes);

  @Query("SELECT r.fecha FROM RankingMensual r ORDER BY r.fecha DESC")
  List<LocalDate> findAllFechas();

  @Query("SELECT p FROM RankingMensual r JOIN r.posiciones p WHERE YEAR(r.fecha) = :anio AND MONTH(r.fecha) = :mes ORDER BY p.posicion ASC")
  Page<PosicionRanking> findPosicionesByAnioYMes(
      @Param("anio") Integer anio,
      @Param("mes") Integer mes,
      Pageable pageable);


}
