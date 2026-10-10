package ar.edu.utn.frba.ddsi.incentivos.models.repositories;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.DonanteId;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia.InsigniaObtenida;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.MisionCompletada;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DonanteRepository extends JpaRepository<Donante, DonanteId> {
  Optional<Donante> findByIdAndTipoDonante(Long id, TipoDonante tipoDonante);
  boolean existsByIdAndTipoDonante(Long id, TipoDonante tipoDonante);
  //Con esto podes conseguir la pagina de insignias especifica de un donante
  @Query("SELECT i FROM Donante d " +
      "JOIN d.misionesCompletadas m " +
      "JOIN m.insigniaObtenida i " +
      "WHERE d.id = :id AND d.tipoDonante = :tipoDonante " +
      "ORDER BY m.fechaCompletada DESC")
  Page<InsigniaObtenida> findInsigniaById(
      @Param("id") Long id,
      @Param("tipoDonante") TipoDonante tipoDonante,
      Pageable pageable);

  @Query("SELECT i FROM Donante d JOIN d.misionesCompletadas i " +
      "WHERE d.id = :id AND d.tipoDonante = :tipoDonante " +
      "ORDER BY i.fechaCompletada DESC")
  Page<MisionCompletada> findMisionesCompletadasById(
      @Param("id") Long id,
      @Param("tipoDonante") TipoDonante tipoDonante,
      Pageable pageable);
}
