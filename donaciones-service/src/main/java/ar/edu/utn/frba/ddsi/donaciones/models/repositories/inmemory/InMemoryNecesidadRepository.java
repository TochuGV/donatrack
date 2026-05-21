package ar.edu.utn.frba.ddsi.donaciones.models.repositories.inmemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.NecesidadRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class InMemoryNecesidadRepository implements NecesidadRepository {
  private final List<Necesidad> necesidades = new ArrayList<>();

  @Override
  public List<Necesidad> findAll() {
    return null;
  }

  @Override
  public Optional<Necesidad> findById(Long id) {
    return Optional.empty();
  }

  @Override
  public Necesidad save(Necesidad necesidad) {
    return null;
  }

  @Override
  public void delete(Long id) {

  }
}