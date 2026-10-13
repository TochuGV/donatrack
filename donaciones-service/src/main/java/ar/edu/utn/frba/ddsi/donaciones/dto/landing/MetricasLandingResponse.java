package ar.edu.utn.frba.ddsi.donaciones.dto.landing;

public record MetricasLandingResponse(
  long donacionesUltimoAnio,
  long donantesRegistrados,
  long entidadesAliadas
) {}