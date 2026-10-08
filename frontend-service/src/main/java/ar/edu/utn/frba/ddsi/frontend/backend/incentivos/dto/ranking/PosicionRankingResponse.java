package ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.ranking;

import java.util.List;

public record PosicionRankingResponse(
    List<PosicionRankingDTO> topTresDonantes,
    PosicionRankingDTO posicionPropia,
    String mensajePersonalizado
) {
}
