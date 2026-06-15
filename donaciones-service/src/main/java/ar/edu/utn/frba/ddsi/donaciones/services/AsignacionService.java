package ar.edu.utn.frba.ddsi.donaciones.services;


import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.CandidatosAsignacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.PuntajeNecesidadDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion.CandidatosAsignacionDonacion;

import java.util.List;

public interface AsignacionService {
  List<CandidatosAsignacionDonacion> generarRankings();

  void cargarRankings();

  List<CandidatosAsignacionResponse> obtenerRankingsDelDia();

  void confirmarAsignacion(Long idDonacion, Long idNecesidadElegida);

  PuntajeNecesidadDTO obtenerPuestoCandidatoPorDonacion(Long idDonacion, String algoritmo, Integer puesto);
}
