package ar.edu.utn.frba.ddsi.logistica.models.repositories.morphia;

import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.RutaRepository;
import dev.morphia.Datastore;
import dev.morphia.query.filters.Filters;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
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
  public Optional<Ruta> findById(String id) {
    if (isInvalidId(id)) return Optional.empty();

    return Optional.ofNullable(
      this.datastore.find(Ruta.class).filter(Filters.eq("_id", new ObjectId(id))).first()
    );
  }

  @Override
  public Optional<Ruta> findByEntregaId(String id) {
    if (isInvalidId(id)) return Optional.empty();

    return Optional.ofNullable(
      this.datastore.find(Ruta.class).filter(Filters.eq("paradas.entregaAsociada", new ObjectId(id))).first()
    );
  }

  @Override
  public Optional<Ruta> findByCamionId(String id) {
    if (isInvalidId(id)) return Optional.empty();

    return Optional.ofNullable(
      this.datastore.find(Ruta.class).filter(Filters.eq("camionAsociado", new ObjectId(id))).first()
    );
  }

  @Override
  public Ruta save(Ruta ruta) {
    this.datastore.save(ruta);
    return ruta;
  }

  private boolean isInvalidId(String id) {
    return id == null || !ObjectId.isValid(id);
  }
}
