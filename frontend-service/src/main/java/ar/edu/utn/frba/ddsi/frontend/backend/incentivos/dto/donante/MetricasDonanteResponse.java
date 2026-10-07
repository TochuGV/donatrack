package ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.donante;

import java.util.List;

public record MetricasDonanteResponse(
    Long id,
    String nombre,
    String categoria,
    MisionEnProgresoDTO misionActual,
    MisionEnProgresoDTO misionSiguiente,
    List<MisionCompletadaResponse> misionesCompletadas
) {}
