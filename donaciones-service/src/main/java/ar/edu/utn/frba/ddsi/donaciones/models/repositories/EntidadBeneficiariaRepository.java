package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;

import java.util.List;
import java.util.Optional;

public interface EntidadBeneficiariaRepository {
  List<EntidadBeneficiaria> findAll();
  Optional<EntidadBeneficiaria> findById(Long id);
  EntidadBeneficiaria save(EntidadBeneficiaria entidad);
  Optional<EntidadBeneficiaria> delete(Long idEntidad);
}