package ar.edu.utn.frba.ddsi.logistica.models.repositories.morphia;

import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.generadorRutas.RequestIdRuta;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.RequestIdRutaRepository;
import dev.morphia.Datastore;
import dev.morphia.query.filters.Filters;
import lombok.RequiredArgsConstructor;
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
  public List<RequestIdRuta> findAllPendientes() {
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
