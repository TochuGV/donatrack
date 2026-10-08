package ar.edu.utn.frba.ddsi.logistica.models.repositories;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import java.util.List;
import java.util.Optional;

public interface CamionRepository {
  List<Camion> findAll();
  Optional<Camion> findById(String id);
  Optional<Camion> findByPatente(String patente);
  List<Camion> findRandomAvailable(int cantidad);
  Camion save(Camion camion);
  void delete(Camion camion);
}
