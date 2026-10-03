package ar.edu.utn.frba.ddsi.frontend.services;

import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion.CandidatosAsignacionResponse;
import java.util.List;

public interface AsignacionService {
  List<CandidatosAsignacionResponse> obtenerRankingsDelDia();
  void confirmarAsignacion(Long idDonacion, Long idNecesidadElegida);
}
