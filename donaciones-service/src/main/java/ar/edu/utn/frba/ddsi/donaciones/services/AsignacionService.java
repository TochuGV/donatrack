package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.CandidatoEntidadResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.CandidatosAsignacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion.CandidatosAsignacionDonacion;

import java.util.List;

public interface AsignacionService {
  List<CandidatosAsignacionDonacion> generarRankings();
  void cargarRankings();
  List<CandidatosAsignacionResponse> obtenerRankingsDelDia();
  DonacionResponse confirmarAsignacion(Long idDonacion, Long idNecesidadElegida);
  List<CandidatoEntidadResponse> obtenerCandidatosParaDonacion(Long idDonacion);
}
