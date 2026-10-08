package ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.ranking;

import java.util.List;

public record AnioRegistradoResponse(
    Integer anio,
    List<Integer> meses
) {
}
