package ar.edu.utn.frba.ddsi.incentivos.models.repositories;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import java.util.Optional;

public interface DonanteRepository {
  Optional<Donante> findById(Long id);
}
