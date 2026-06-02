package ar.edu.utn.frba.ddsi.incentivos.models.repositories.inmemory;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.ReferenciaExterna;
import ar.edu.utn.frba.ddsi.incentivos.models.repositories.DonanteRepository;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryDonanteRepository implements DonanteRepository {
  private final List<Donante> donantes = new ArrayList<>();
  private final AtomicLong idGenerator = new AtomicLong(1);

  @Override
  public Optional<Donante> findById(Long id) {
    return donantes.stream().filter(d -> d.getId().equals(id)).findFirst();
  }

  @Override
  public List<Donante> findAll() {
    return new ArrayList<>(donantes);
  }
  
  @Override
  public Optional<Donante> findByReferenciaExterna(ReferenciaExterna referenciaExterna) {
    return donantes.stream().filter(d -> d.getReferencia().equals(referenciaExterna)).findFirst();
  }

  @Override
  public Donante save(Donante donante) {
    if (donante.getId() == null) {
      donante.setId(idGenerator.getAndIncrement()); // TODO: Ver una forma más segura de asignar un ID.
      donantes.add(donante);
    }
    return donante;
  }
}
