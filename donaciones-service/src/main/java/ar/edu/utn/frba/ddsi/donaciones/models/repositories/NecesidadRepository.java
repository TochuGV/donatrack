package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;

import java.util.List;
import java.util.Optional;

public interface NecesidadRepository {
  List<Necesidad> findAll();
  Optional<Necesidad> findById(Long id);
  Necesidad save(Necesidad necesidad);
  void delete(Necesidad necesidad);
  List<Necesidad> findByEntidadBeneficiaria(EntidadBeneficiaria entidad);
  void deleteAll(List<Necesidad>necesidades);
}