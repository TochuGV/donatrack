package ar.edu.utn.frba.ddsi.incentivos.dto.ranking;

import java.util.List;

public record AnioRegistradoResponse(
    Integer anio,
    List<Integer> meses
) {
}
