package ar.edu.utn.frba.ddsi.frontend.donaciones.dto.donacion;

import java.util.List;

public record RankingDTO (
  List<PuntajeNecesidadDTO> candidatos,
  String algoritmoOrigen
){}
