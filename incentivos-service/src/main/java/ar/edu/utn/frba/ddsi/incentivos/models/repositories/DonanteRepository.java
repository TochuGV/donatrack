package ar.edu.utn.frba.ddsi.incentivos.models.repositories;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import org.apache.logging.log4j.simple.internal.SimpleProvider;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.ReferenciaExterna;

import java.util.List;
import java.util.Optional;

public interface DonanteRepository {
  List<Donante> findAll();
  Optional<Donante> findById(Long id);
  Optional<Donante> findByReferenciaExterna(ReferenciaExterna referenciaExterna);
  Donante save(Donante donante);
}
