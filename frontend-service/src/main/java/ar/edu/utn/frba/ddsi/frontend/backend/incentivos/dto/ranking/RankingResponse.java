package ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.ranking;

import ar.edu.utn.frba.ddsi.common.dto.error.PageResponse;
import java.time.LocalDate;
import java.util.List;

public record RankingResponse(
    Long id,
    LocalDate fecha,
    PageResponse<PosicionRankingDTO> posiciones,
    Integer cantDonantesActivos,
    Integer cantMisionesCompletadas
) {}
