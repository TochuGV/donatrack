package ar.edu.utn.frba.ddsi.logistica.models.repositories.morphia;

import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.generadorRutas.RequestIdRuta;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.EntregaRepository;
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
  public Page<Entrega> findEntregasEnTrasladoByEntidadId(Long entidadId, Pageable pageable) {
    var query = this.datastore.find(Entrega.class).filter(
        Filters.eq("donaciones.idEntidad", entidadId),

        // Buscamos dentro del array el elemento que tenga fechaFin nula y sea EN_TRASLADO
        Filters.elemMatch("historialEstadosEntrega",
            Filters.and(
                Filters.eq("estadoEntrega", EstadoEntrega.EN_TRASLADO),
                Filters.eq("fechaFin", null)
            )
        )
    );

    long total = query.count();

    FindOptions findOptions = new FindOptions()
        .skip((int) pageable.getOffset())
        .limit(pageable.getPageSize());

    try (var cursor = this.datastore.find(Entrega.class, findOptions).iterator()) {
      List<Entrega> entregas = cursor.toList();
      return new PageImpl<>(entregas, pageable, total);
    }
  }

  @Override
  public Page<Entrega> findEntregasEnTrasladoByDonanteId(Long donanteId, Pageable pageable) {
    var query = this.datastore.find(Entrega.class).filter(
        Filters.or(
            Filters.eq("donaciones.idDonanteHumano", donanteId),
            Filters.eq("donaciones.idDonanteJuridico", donanteId)
        ),
        Filters.elemMatch("historialEstadosEntrega",
            Filters.and(
                Filters.eq("estadoEntrega", EstadoEntrega.EN_TRASLADO),
                Filters.eq("fechaFin", null)
            )
        )
    );

    long total = query.count();

    FindOptions findOptions = new FindOptions()
        .skip((int) pageable.getOffset())
        .limit(pageable.getPageSize());

    try (var cursor = this.datastore.find(Entrega.class, findOptions).iterator()) {
      List<Entrega> entregas = cursor.toList();
      return new PageImpl<>(entregas, pageable, total);
    }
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
