package ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion;

import java.util.List;

public record RankingDTO (
  List<PuntajeNecesidadDTO> candidatos,
  String algoritmoOrigen
){}
