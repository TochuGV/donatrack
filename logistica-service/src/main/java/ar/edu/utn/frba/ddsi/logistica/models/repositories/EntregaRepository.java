package ar.edu.utn.frba.ddsi.logistica.models.repositories;

import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;

public interface EntregaRepository {
  Entrega save(Entrega entrega);
}
