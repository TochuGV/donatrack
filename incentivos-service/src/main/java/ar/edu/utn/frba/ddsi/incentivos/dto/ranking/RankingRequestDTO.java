package ar.edu.utn.frba.ddsi.incentivos.dto.ranking;


import java.time.LocalDate;
import java.util.List;

public record RankingRequestDTO(
    LocalDate fecha,
    List<PosicionRankingDTO> posiciones
) {}
