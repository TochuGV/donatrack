package ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.ranking;

import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.enums.TipoDonante;

public record PosicionRankingDTO(
    Long idDonante,
    TipoDonante tipoDonante,
    String nombre,
    String categoria,
    Integer cantidadMisionesCompletadas,
    Integer posicion
) {}

