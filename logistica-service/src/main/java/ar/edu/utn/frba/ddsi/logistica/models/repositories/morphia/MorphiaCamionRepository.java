package ar.edu.utn.frba.ddsi.logistica.models.repositories.morphia;

import ar.edu.utn.frba.ddsi.logistica.dto.camion.MetricasCamionesResponse;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.CamionRepository;
import dev.morphia.Datastore;
import dev.morphia.query.FindOptions;
import dev.morphia.query.filters.Filters;
import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MorphiaCamionRepository implements CamionRepository {
  private final Datastore datastore;

  @Override
  public Page<Camion> findAll(Pageable pageable) {

    long total = this.datastore.find(Camion.class).count();

    FindOptions findOptions = new FindOptions()
        .skip((int) pageable.getOffset())
        .limit(pageable.getPageSize());

    try (var cursor = this.datastore.find(Camion.class, findOptions).iterator()) {
      List<Camion> camiones = cursor.toList();
      return new PageImpl<>(camiones, pageable, total);
    }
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
      this.datastore.find(Camion.class).filter(Filters.eq("patente", patente)).first()
    );
  }

  @Override
  public boolean existsByPatente(String patente) {
    return this.datastore.find(Camion.class).filter(Filters.eq("patente", patente)).count() > 0;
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

  @Override
  public MetricasCamionesResponse obtenerMetricas() {
    long total = this.datastore.find(Camion.class).count();
    long disponibles = this.datastore.find(Camion.class).filter(Filters.eq("disponible", true)).count();
    long enRuta = total - disponibles;

    Document groupDoc = this.datastore.getDatabase().getCollection("camion").aggregate(List.of(
        new Document("$group", new Document("_id", null)
            .append("cargaTotal", new Document("$sum", "$capacidadDeCarga.valor"))
            .append("volumenTotal", new Document("$sum", "$capacidadEnVolumen.valor"))
        )
    )).first();

    double cargaTotal = (groupDoc != null && groupDoc.get("cargaTotal") != null)
        ? ((Number) groupDoc.get("cargaTotal")).doubleValue() : 0.0;
    double volumenTotal = (groupDoc != null && groupDoc.get("volumenTotal") != null)
        ? ((Number) groupDoc.get("volumenTotal")).doubleValue() : 0.0;

    return new MetricasCamionesResponse(total, disponibles, enRuta, cargaTotal, volumenTotal);
  }
}
