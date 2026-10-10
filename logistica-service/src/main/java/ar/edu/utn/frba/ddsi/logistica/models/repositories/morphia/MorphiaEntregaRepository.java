package ar.edu.utn.frba.ddsi.logistica.models.repositories.morphia;

import ar.edu.utn.frba.ddsi.logistica.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.generadorRutas.RequestIdRuta;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.EntregaRepository;
import dev.morphia.Datastore;
import dev.morphia.query.FindOptions;
import dev.morphia.query.filters.Filters;
import java.util.Objects;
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
  public Optional<String> findByDonacionId(Long donacionId) {
    if (donacionId == null) {
      return Optional.empty();
    }

    // 1. Buscamos la entrega que contiene la donación
    Entrega entrega = this.datastore.find(Entrega.class)
        .filter(Filters.eq("donaciones.id", donacionId))
        .first();

    // 2. Encapsulamos con ofNullable y extraemos el String del ID
    return Optional.ofNullable(entrega)
        .map(e -> e.getId().toString()); // o e.getIdAsString() según como tengas definido el getter
  }

  @Override
  public Page<Donacion> findDonacionesEnTrasladoByDonanteId(Long humanoId, Long juridicaId, Pageable pageable) {
    // Validamos cuál de los dos IDs está informado
    if (humanoId == null && juridicaId == null) {
      return new PageImpl<>(List.of(), pageable, 0);
    }

    // Construimos el filtro de la base de datos según corresponda
    dev.morphia.query.filters.Filter donanteFilter = humanoId != null
        ? Filters.eq("donaciones.idDonanteHumano", humanoId)
        : Filters.eq("donaciones.idDonanteJuridico", juridicaId);

    var query = this.datastore.find(Entrega.class).filter(
        donanteFilter,
        Filters.elemMatch("historialEstadosEntrega",
            Filters.and(
                Filters.eq("estadoEntrega", EstadoEntrega.EN_TRASLADO),
                Filters.eq("fechaFin", null)
            )
        )
    );

    // Consulta en la BD para traer las entregas filtradas
    try (var cursor = query.iterator()) {
      List<Entrega> entregas = cursor.toList();

      // Filtrado de donaciones en memoria usando exactamente el ID que corresponda
      List<Donacion> donacionesFiltradas = entregas.stream()
          .flatMap(entrega -> entrega.obtenerDonaciones().stream())
          .filter(d -> {
            if (humanoId != null) {
              return Objects.equals(d.getIdDonanteHumano(), humanoId);
            } else {
              return Objects.equals(d.getIdDonanteJuridico(), juridicaId);
            }
          })
          .toList();

      long total = donacionesFiltradas.size();

      // Paginación segura en memoria basada en el Pageable
      int start = (int) pageable.getOffset();
      int end = Math.min((start + pageable.getPageSize()), donacionesFiltradas.size());

      List<Donacion> donacionesPaginadas = (start <= end) ? donacionesFiltradas.subList(start, end) : List.of();

      return new PageImpl<>(donacionesPaginadas, pageable, total);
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
