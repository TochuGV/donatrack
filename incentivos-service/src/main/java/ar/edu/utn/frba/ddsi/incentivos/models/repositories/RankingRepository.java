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
  @Query("SELECT r FROM RankingMensual r WHERE r.fecha >= :inicio AND r.fecha < :fin")
  Optional<RankingMensual> findByRangoFecha(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

  @Query("SELECT r.fecha FROM RankingMensual r ORDER BY r.fecha DESC")
  List<LocalDate> findAllFechas();

  @Query("SELECT p FROM RankingMensual r JOIN r.posiciones p WHERE r.fecha >= :inicio AND r.fecha < :fin ORDER BY p.posicion ASC")
  Page<PosicionRanking> findPosicionesByRangoFecha(
      @Param("inicio") LocalDate inicio,
      @Param("fin") LocalDate fin,
      Pageable pageable);

  Optional<RankingMensual> findTopByOrderByFechaDesc();
}
