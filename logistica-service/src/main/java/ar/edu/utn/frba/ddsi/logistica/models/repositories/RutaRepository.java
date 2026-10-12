package ar.edu.utn.frba.ddsi.logistica.models.repositories;

import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.EstadoRuta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface RutaRepository {
  Page<Ruta> findAll(Pageable pageable);
  List<Ruta> findAllList();
  Optional<Ruta> findById(String id);
  Optional<Ruta> findByEntregaId(String id);
  Optional<Ruta> findByCamionId(String id);
  Ruta save(Ruta ruta);
  long count();
  long countByEstadoActual(EstadoRuta estado);
}
