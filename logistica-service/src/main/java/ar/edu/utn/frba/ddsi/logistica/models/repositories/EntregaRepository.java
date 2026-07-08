package ar.edu.utn.frba.ddsi.logistica.models.repositories;

import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import java.util.List;
import java.util.Optional;

public interface EntregaRepository {
  Entrega save(Entrega entrega);
  List<Entrega> findAll();
  Optional<Entrega> findById(Long idEntrega);
  void delete(Entrega entrega);
}
