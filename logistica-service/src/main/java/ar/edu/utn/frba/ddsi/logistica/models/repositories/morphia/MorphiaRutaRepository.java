package ar.edu.utn.frba.ddsi.logistica.models.repositories.morphia;

import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.RutaRepository;
import dev.morphia.Datastore;
import dev.morphia.query.filters.Filters;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MorphiaRutaRepository implements RutaRepository {
  private final Datastore datastore;

  @Override
  public List<Ruta> findAll() {
    return this.datastore.find(Ruta.class).stream().toList();
  }

  @Override
  public Optional<Ruta> findById(Long id) {
    return Optional.ofNullable(
      this.datastore.find(Ruta.class).filter(Filters.eq("_id", id)).first()
    );
  }

  @Override
  public Optional<Ruta> findByEntregaId(Long id) {
    return Optional.ofNullable(
      this.datastore.find(Ruta.class)
        .filter(Filters.eq("paradas.entregaAsociada._id", id))
        .first()
    );
  }

  @Override
  public Optional<Ruta> findByCamionId(Long id) {
    return Optional.ofNullable(
      this.datastore.find(Ruta.class)
        .filter(Filters.eq("camionAsociado._id", id))
        .first()
    );
  }

  @Override
  public Ruta save(Ruta ruta) {
    this.datastore.save(ruta);
    return ruta;
  }
}
