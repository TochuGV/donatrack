package ar.edu.utn.frba.ddsi.incentivos.models.repositories;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.ReferenciaExterna;
import java.util.Optional;

public interface DonanteRepository {
  Optional<Donante> findById(Long id);
  Optional<Donante> findByReferenciaExterna(ReferenciaExterna referenciaExterna);
  void save(Donante donante);
}
