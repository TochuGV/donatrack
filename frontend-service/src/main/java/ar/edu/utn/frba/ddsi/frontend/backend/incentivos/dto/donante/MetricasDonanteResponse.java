package ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.donante;

import java.util.List;

public record MetricasDonanteResponse(
    Long id,
    String nombre,
    String categoria,
    MisionEnProgresoDTO misionAnterior,
    MisionEnProgresoDTO misionActual,
    List<MisionEnProgresoDTO> misionesSiguientes,
    List<MisionCompletadaResponse> misionesCompletadas
) {}
