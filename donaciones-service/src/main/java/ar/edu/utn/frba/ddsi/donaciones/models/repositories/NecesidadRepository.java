package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;

import java.util.List;
import java.util.Optional;

public interface NecesidadRepository {
  List<Necesidad> findAll();
  Optional<Necesidad> findById(Long id);
  Necesidad save(Necesidad necesidad);
  Optional<Necesidad> delete(Long id);
}