package ar.edu.utn.frba.ddsi.frontend.incentivos.dto.ranking;

import ar.edu.utn.frba.ddsi.frontend.incentivos.enums.TipoDonante;

public record PosicionRankingDTO(
    Long idDonante,
    TipoDonante tipoDonante,
    Integer cantidadMisionesCompletadas,
    Integer posicion
) {}

