package ar.edu.utn.frba.ddsi.donaciones.models.repositories;


import ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion.CandidatosAsignacionDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;

import java.util.List;
import java.util.Optional;

public interface AsignacionRepository {
  List<CandidatosAsignacionDonacion> findAll();
  Optional<CandidatosAsignacionDonacion> findByIdDonacion(Long idDonacionBuscada);
  List<CandidatosAsignacionDonacion> saveAll(List<CandidatosAsignacionDonacion> rankingsDelDia);
  void deleteByIdDonacion(Long idDonacion);
}
