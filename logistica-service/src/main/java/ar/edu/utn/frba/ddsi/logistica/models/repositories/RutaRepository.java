package ar.edu.utn.frba.ddsi.logistica.models.repositories;


import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import java.util.List;
import java.util.Optional;

public interface RutaRepository {
  List<Ruta> findAll();
  Optional<Ruta> findById(Long id);
  Optional<Ruta> findByEntregaId(Long idEntrega);
  Optional<Ruta> findByCamionId(Long id);
  Ruta save(Ruta ruta);
}
