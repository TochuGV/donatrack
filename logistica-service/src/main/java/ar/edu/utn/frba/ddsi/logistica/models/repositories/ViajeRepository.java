package ar.edu.utn.frba.ddsi.logistica.models.repositories;

import ar.edu.utn.frba.ddsi.logistica.models.entities.viaje.Viaje;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ViajeRepository {
  Page<Viaje> findAll(Pageable pageable);
  List<Viaje> findAll();
  Optional<Viaje> findById(String id);
  Viaje save(Viaje viaje);
  Optional<Viaje> findByRutaId(String id);
}
