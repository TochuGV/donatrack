package ar.edu.utn.frba.ddsi.logistica.models.repositories.morphia;

import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.generadorRutas.RequestIdRuta;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.RequestIdRutaRepository;
import dev.morphia.Datastore;
import dev.morphia.query.FindOptions;
import dev.morphia.query.filters.Filters;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MorphiaRequestIdRutaRepository implements RequestIdRutaRepository {
  private final Datastore datastore;

  @Override
  public List<RequestIdRuta> findAll() {
    return this.datastore.find(RequestIdRuta.class).stream().toList();
  }

  @Override
  public Optional<RequestIdRuta> findById(String requestId) {
    if (requestId == null || requestId.isEmpty()) return Optional.empty();

    return Optional.ofNullable(
      this.datastore.find(RequestIdRuta.class)
        .filter(Filters.eq("_id", requestId))
        .first()
    );
  }

  @Override
  public RequestIdRuta save(RequestIdRuta requestId) {
    this.datastore.save(requestId);
    return requestId;
  }

  @Override
  public Page<RequestIdRuta> findAllPendientes(Pageable pageable) {
    // 1. Contar el total aplicando el filtro con .count()
    long total = this.datastore.find(RequestIdRuta.class)
        .filter(Filters.size("historialEstadosRequestRuta", 1))
        .count();

    // 2. Configurar opciones de paginación
    FindOptions findOptions = new FindOptions()
        .skip((int) pageable.getOffset())
        .limit(pageable.getPageSize());

    // 3. Aplicar el filtro a la consulta y pasar el FindOptions al iterator()
    try (var cursor = this.datastore.find(RequestIdRuta.class, findOptions)
        .filter(Filters.size("historialEstadosRequestRuta", 1))
        .iterator()) {

      List<RequestIdRuta> requests = cursor.toList();
      return new PageImpl<>(requests, pageable, total);
    }
  }


  @Override
  public List<RequestIdRuta> findAllPendientesList() {
    return this.datastore.find(RequestIdRuta.class)
        .filter(Filters.size("historialEstadosRequestRuta", 1)) // El estado inicial, pendiente.
        .stream()
        .toList();
  }


  @Override
  public void saveAll(List<RequestIdRuta> requests) {
    this.datastore.save(requests);
  }

  @Override
  public long countPendientes() {
    return this.datastore.find(RequestIdRuta.class)
      .filter(Filters.size("historialEstadosRequestRuta", 1))
      .count();
  }
}
