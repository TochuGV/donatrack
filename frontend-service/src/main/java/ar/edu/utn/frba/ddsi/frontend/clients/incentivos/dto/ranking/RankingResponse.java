package ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.ranking;

import ar.edu.utn.frba.ddsi.common.dto.pageable.PageResponse;
import java.time.LocalDate;

public record RankingResponse(
    Long id,
    LocalDate fecha,
    PageResponse<PosicionRankingDTO> posiciones,
    Integer cantDonantesActivos,
    Integer cantMisionesCompletadas
) {}
