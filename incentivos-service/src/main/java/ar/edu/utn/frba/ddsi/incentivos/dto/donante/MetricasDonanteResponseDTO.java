package ar.edu.utn.frba.ddsi.incentivos.dto.donante;

import java.util.List;

public record MetricasDonanteResponseDTO(
  String categoria,
  MisionEnProgresoDTO misionActual,
  List<MisionCompletadaResponseDTO> misionesCompletadas
) {}
