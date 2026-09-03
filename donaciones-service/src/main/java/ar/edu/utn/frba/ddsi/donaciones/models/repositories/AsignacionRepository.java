package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion.CandidatosAsignacionDonacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AsignacionRepository extends JpaRepository<CandidatosAsignacionDonacion, Long> {
  Optional<CandidatosAsignacionDonacion> findByDonacion_Id(Long idDonacionBuscada);
  void deleteByDonacion_Id(Long idDonacion);
}
