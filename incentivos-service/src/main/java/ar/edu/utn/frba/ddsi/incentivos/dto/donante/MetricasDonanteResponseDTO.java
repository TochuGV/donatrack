package ar.edu.utn.frba.ddsi.incentivos.dto.donante;

import java.util.List;

public record MetricasDonanteResponseDTO(
    Long id,
    String nombre,
    String categoria,
    MisionEnProgresoDTO misionActual,
    List<MisionCompletadaResponseDTO> misionesCompletadas
) {}
