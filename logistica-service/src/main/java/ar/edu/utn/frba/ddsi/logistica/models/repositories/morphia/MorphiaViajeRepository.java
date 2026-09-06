package ar.edu.utn.frba.ddsi.logistica.models.repositories.morphia;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.dashboard.Viaje;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.ViajeRepository;
import dev.morphia.Datastore;
import dev.morphia.query.filters.Filters;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MorphiaViajeRepository implements ViajeRepository {
  private final Datastore datastore;

  @Override
  public List<Viaje> findAll() {
    return this.datastore.find(Viaje.class).stream().toList();
  }

  @Override
  public Optional<Viaje> findById(String id) {
    if (isInvalidId(id)) return Optional.empty();

    return Optional.ofNullable(
      this.datastore.find(Viaje.class).filter(Filters.eq("_id", new ObjectId(id))).first()
    );
  }

  @Override
  public Viaje save(Viaje viaje) {
    this.datastore.save(viaje);
    return viaje;
  }

  @Override
  public Optional<Viaje> findByRutaId(String id) {
    if (isInvalidId(id)) return Optional.empty();

    return Optional.ofNullable(
      this.datastore.find(Viaje.class).filter(Filters.eq("ruta", new ObjectId(id))).first()
    );
  }

  private boolean isInvalidId(String id) {
    return id == null || !ObjectId.isValid(id);
  }
}
