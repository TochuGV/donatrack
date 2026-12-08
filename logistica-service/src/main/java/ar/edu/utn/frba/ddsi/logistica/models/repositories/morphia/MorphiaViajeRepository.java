package ar.edu.utn.frba.ddsi.logistica.models.repositories.morphia;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.viaje.Viaje;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.ViajeRepository;
import dev.morphia.Datastore;
import dev.morphia.query.FindOptions;
import dev.morphia.query.filters.Filters;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MorphiaViajeRepository implements ViajeRepository {
  private final Datastore datastore;

  @Override
  public Page<Viaje> findAll(Pageable pageable) {

    //return this.datastore.find(Viaje.class).stream().toList();
    long total = this.datastore.find(Viaje.class).count();

    FindOptions findOptions = new FindOptions()
        .skip((int) pageable.getOffset())
        .limit(pageable.getPageSize());

    try (var cursor = this.datastore.find(Viaje.class, findOptions).iterator()) {
      List<Viaje> viajes = cursor.toList();
      return new PageImpl<>(viajes, pageable, total);
    }
  }

  @Override
  public List<Viaje> findAll() {
    try (var cursor = this.datastore.find(Viaje.class).iterator()) {
      return cursor.toList();
    }
  }

  @Override
  public List<Viaje> findAllActivos() {
    try (var cursor = this.datastore.find(Viaje.class)
        .filter(Filters.eq("activo", true))
        .iterator()) {
      return cursor.toList();
    }
  }
  @Override
  public Optional<Viaje> findById(String id) {
    if (isInvalidId(id)) return Optional.empty();

    return Optional.ofNullable(
      this.datastore.find(Viaje.class).filter(Filters.eq("_id", new ObjectId(id))).first()
    );
  }

  @Override
  public Optional<Viaje> findByEntregaId(String entregaId) {
    if (entregaId == null || !ObjectId.isValid(entregaId)) {
      return Optional.empty();
    }

    return Optional.ofNullable(
        this.datastore.find(Viaje.class)
            .filter(Filters.eq("ruta.paradas.entregaAsociada", new ObjectId (entregaId)))
            .first()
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
      this.datastore.find(Viaje.class).filter(Filters.eq("ruta._id", new ObjectId(id))).first()
    );
  }

  private boolean isInvalidId(String id) {
    return id == null || !ObjectId.isValid(id);
  }
}
