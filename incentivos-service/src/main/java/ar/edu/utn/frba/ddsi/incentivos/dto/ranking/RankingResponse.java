package ar.edu.utn.frba.ddsi.incentivos.dto.ranking;


import java.time.LocalDate;
import java.util.List;

public record RankingResponse(
    Long id,
    LocalDate fecha,
    List<PosicionRankingDTO> posiciones,
    Integer cantDonantesActivos,
    Integer cantMisionesCompletadas
) {}
