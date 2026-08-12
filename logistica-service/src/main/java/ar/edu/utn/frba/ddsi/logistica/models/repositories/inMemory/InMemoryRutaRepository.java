package ar.edu.utn.frba.ddsi.logistica.models.repositories.inMemory;

import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.RutaRepository;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryRutaRepository  implements RutaRepository {
  private final List<Ruta> rutas = new ArrayList<>();
  private final AtomicLong idGenerator = new AtomicLong(1);

  @Override
  public List<Ruta> findAll() {
    return new ArrayList<>(rutas);
  }

  @Override
  public Optional<Ruta> findById(Long id) {
    return rutas.stream().filter(r -> r.getId().equals(id)).findFirst();
  }

  @Override
  public Optional<Ruta> findByEntregaId(Long id) {
    return rutas.stream()
      .filter(r -> r.getParadas().stream()
        .anyMatch(parada -> parada.getEntregaAsociada().getId().equals(id))
      )
      .findFirst();
  }
  @Override
  public Optional<Ruta> findByCamionId(Long id) {
    return rutas.stream().filter(r -> r.getCamionAsociado().getId().equals(id)).findFirst();
  }

  @Override
  public Ruta save(Ruta ruta) {
    if (ruta.getId() == null) {
      ruta.setId(idGenerator.getAndIncrement());
      rutas.add(ruta);
    }
    return ruta;
  }
}
