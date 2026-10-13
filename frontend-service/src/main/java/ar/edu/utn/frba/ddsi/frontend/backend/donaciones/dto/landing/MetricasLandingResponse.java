package ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.landing;

public record MetricasLandingResponse(
  long donacionesUltimoAnio,
  long donantesRegistrados,
  long entidadesAliadas
) {}
