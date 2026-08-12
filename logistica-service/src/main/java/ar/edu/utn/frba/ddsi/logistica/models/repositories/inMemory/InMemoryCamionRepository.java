package ar.edu.utn.frba.ddsi.logistica.models.repositories.inMemory;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.CamionRepository;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryCamionRepository implements CamionRepository {
  private final List<Camion> camiones = new ArrayList<>();
  private final AtomicLong idGenerator = new AtomicLong(1);

  @Override
  public List<Camion> findAll() {
    return new ArrayList<>(camiones);
  }

  @Override
  public Optional<Camion> findById(Long id) {
    return camiones.stream().filter(c -> c.getId().equals(id)).findFirst();
  }

  @Override
  public Camion save(Camion camion) {
    if (camion.getId() == null) {
      camion.setId(idGenerator.getAndIncrement());
      camiones.add(camion);
    }
    return camion;
  }

  @Override
  public void delete(Camion camion) {
    camiones.removeIf(c -> c.getId().equals(camion.getId()));
  }
}
