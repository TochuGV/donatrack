package ar.edu.utn.frba.ddsi.incentivos.dto.ranking;

public record PosicionRankingDTO(
    Long idDonante,
    Integer cantidadMisionesCompletadas,
    Integer posicion
) {}
