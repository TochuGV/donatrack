package ar.edu.utn.frba.ddsi.logistica.models.repositories.morphia;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.EstadoRuta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.generadorRutas.RequestIdRuta;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.RutaRepository;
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
public class MorphiaRutaRepository implements RutaRepository {
  private final Datastore datastore;

  @Override
  public Page<Ruta> findAll(Pageable pageable) {
    long total = this.datastore.find(Ruta.class).count();

    FindOptions findOptions = new FindOptions()
        .skip((int) pageable.getOffset())
        .limit(pageable.getPageSize());

    try (var cursor = this.datastore.find(Ruta.class, findOptions).iterator()) {
      List<Ruta> rutas = cursor.toList();
      return new PageImpl<>(rutas, pageable, total);
    }
  }

    @Override
    public List<Ruta> findAllList() {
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

  @Override
  public long count() {
    return this.datastore.find(Ruta.class).count();
  }

  @Override
  public long countByEstadoActual(EstadoRuta estado) {
    return this.datastore.find(Ruta.class)
        .filter(Filters.elemMatch("historialEstadosRuta",
            Filters.and(
                Filters.eq("estadoRuta", estado),
                Filters.eq("fechaFin", null)
            )
        ))
        .count();
  }

  private boolean isInvalidId(String id) {
    return id == null || !ObjectId.isValid(id);
  }
}
