package ar.edu.utn.frba.ddsi.logistica.models.repositories.morphia;

import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.EntregaRepository;
import dev.morphia.Datastore;
import dev.morphia.query.filters.Filters;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MorphiaEntregaRepository implements EntregaRepository {
  private final Datastore datastore;

  @Override
  public List<Entrega> findAll() {
    return this.datastore.find(Entrega.class).stream().toList();
  }

  @Override
  public Optional<Entrega> findById(String id) {
    if (isInvalidId(id)) return Optional.empty();

    return Optional.ofNullable(
      this.datastore.find(Entrega.class).filter(Filters.eq("_id", new ObjectId(id))).first()
    );
  }

  @Override
  public Entrega save(Entrega entrega) {
    this.datastore.save(entrega);
    return entrega;
  }

  @Override
  public void delete(Entrega entrega) {
    this.datastore.delete(entrega);
  }

  private boolean isInvalidId(String id) {
    return id == null || !ObjectId.isValid(id);
  }
}
