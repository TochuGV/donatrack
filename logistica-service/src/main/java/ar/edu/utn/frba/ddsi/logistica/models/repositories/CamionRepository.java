package ar.edu.utn.frba.ddsi.logistica.models.repositories;

import ar.edu.utn.frba.ddsi.logistica.dto.camion.MetricasCamionesResponse;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CamionRepository {
  Page<Camion> findAll(Pageable pageable);
  Optional<Camion> findById(String id);
  boolean existsByPatente(String patente);
  Optional<Camion> findByPatente(String patente);
  List<Camion> findRandomAvailable(int cantidad);
  Camion save(Camion camion);
  void delete(Camion camion);
  MetricasCamionesResponse obtenerMetricas();
}
