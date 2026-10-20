package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion;

import java.time.LocalDateTime;
import java.util.List;

public record CandidatosAsignacionResponse (
  Long idCandidatoAsignacion,
  Long idDonacion,
  List<RankingDTO> ranking,
  LocalDateTime fechaEjecucion,
  String descripcionDonacion
){}
