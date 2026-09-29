package ar.edu.utn.frba.ddsi.incentivos.models.repositories;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.DonanteId;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.TipoDonante;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DonanteRepository extends JpaRepository<Donante, DonanteId> {
  Optional<Donante> findByIdAndTipoDonante(Long id, TipoDonante tipoDonante);
  boolean existsByIdAndTipoDonante(Long id, TipoDonante tipoDonante);
}
