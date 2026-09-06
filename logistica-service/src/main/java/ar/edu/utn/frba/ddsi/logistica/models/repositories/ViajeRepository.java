package ar.edu.utn.frba.ddsi.logistica.models.repositories;

import ar.edu.utn.frba.ddsi.logistica.models.entities.dashboard.Viaje;
import java.util.List;
import java.util.Optional;

public interface ViajeRepository {
  List<Viaje> findAll();
  Optional<Viaje> findById(String id);
  Viaje save(Viaje viaje);
  Optional<Viaje> findByRutaId(String id);
}
