package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EntidadBeneficiariaRepository extends JpaRepository<EntidadBeneficiaria, Long> {
  Page<EntidadBeneficiaria> findAll(Pageable pageable);
  Page<EntidadBeneficiaria> findByRazonSocialContainingIgnoreCase(String razonSocial, Pageable pageable);
  Optional<EntidadBeneficiaria> findByUsuarioId(Long usuarioId);
  boolean existsByIdAndUsuarioId(Long id, Long usuarioId);
}