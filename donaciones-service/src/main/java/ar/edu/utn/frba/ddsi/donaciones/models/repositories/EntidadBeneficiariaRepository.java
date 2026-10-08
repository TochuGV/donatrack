package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EntidadBeneficiariaRepository extends JpaRepository<EntidadBeneficiaria, Long> {
  List<EntidadBeneficiaria> findByRazonSocialContainingIgnoreCase(String razonSocial);
  Optional<EntidadBeneficiaria> findByUsuarioId(Long usuarioId);
  boolean existsByIdAndUsuarioId(Long id, Long usuarioId);
}