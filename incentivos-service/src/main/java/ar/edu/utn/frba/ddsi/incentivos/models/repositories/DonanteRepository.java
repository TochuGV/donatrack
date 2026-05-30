package ar.edu.utn.frba.ddsi.incentivos.models.repositories;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import org.apache.logging.log4j.simple.internal.SimpleProvider;
import java.util.List;
import java.util.Optional;

public interface DonanteRepository {
  Optional<Donante> findById(Long id);
  List<Donante> findAll();
}
