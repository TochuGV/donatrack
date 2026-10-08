package ar.edu.utn.frba.ddsi.logistica.models.repositories.morphia;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.CamionRepository;
import dev.morphia.Datastore;
import dev.morphia.query.filters.Filters;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MorphiaCamionRepository implements CamionRepository {
  private final Datastore datastore;

  @Override
  public List<Camion> findAll() {
    return this.datastore.find(Camion.class).stream().toList();
  }

  @Override
  public Optional<Camion> findById(String id) {
    return Optional.ofNullable(
      this.datastore.find(Camion.class).filter(Filters.eq("_id", new ObjectId(id))).first()
    );
  }

  @Override
  public Optional<Camion> findByPatente(String patente) {
    return Optional.ofNullable(
        this.datastore.find(Camion.class).filter(Filters.eq("patente", patente)).first());
  }

  @Override
  public List<Camion> findRandomAvailable(int cantidad) {
    try (var cursor = this.datastore.aggregate(Camion.class)
      .match(Filters.eq("disponible", true))
      .sample(cantidad)
      .execute(Camion.class)) {
      return cursor.toList();
    }
  }

  @Override
  public Camion save(Camion camion) {
    this.datastore.save(camion);
    return camion;
  }

  @Override
  public void delete(Camion camion) {
    this.datastore.delete(camion);
  }
}
