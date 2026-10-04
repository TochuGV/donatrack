package ar.edu.utn.frba.ddsi.frontend.incentivos.dto.donante;

import java.util.List;

public record MetricasDonanteResponse(
    Long id,
    String nombre,
    String categoria,
    MisionEnProgresoDTO misionActual,
    List<MisionCompletadaResponse> misionesCompletadas
) {}
