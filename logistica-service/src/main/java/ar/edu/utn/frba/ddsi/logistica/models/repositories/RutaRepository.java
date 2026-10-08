package ar.edu.utn.frba.ddsi.logistica.models.repositories;

import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.EstadoRuta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import java.util.List;
import java.util.Optional;

public interface RutaRepository {
  List<Ruta> findAll();
  Optional<Ruta> findById(String id);
  Optional<Ruta> findByEntregaId(String id);
  Optional<Ruta> findByCamionId(String id);
  Ruta save(Ruta ruta);
  long count();
  long countByEstadoActual(EstadoRuta estado);
}
