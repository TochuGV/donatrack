package ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.ranking;

import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.enums.TipoDonante;

public record PosicionRankingDTO(
    Long idDonante,
    TipoDonante tipoDonante,
    String nombre,
    String categoria,
    Integer cantidadMisionesCompletadas,
    Integer posicion
) {}

