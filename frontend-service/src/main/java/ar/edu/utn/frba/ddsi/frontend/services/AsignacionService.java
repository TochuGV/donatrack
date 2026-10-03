package ar.edu.utn.frba.ddsi.frontend.services;

import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion.CandidatosAsignacionResponse;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion.DonacionResponse;
import java.util.List;

public interface AsignacionService {
  List<CandidatosAsignacionResponse> obtenerRankingsDelDia();
  DonacionResponse confirmarAsignacion(Long idDonacion, Long idNecesidadElegida);
}
