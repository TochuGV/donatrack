package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.landing;

public record MetricasLandingResponse(
  long donacionesUltimoAnio,
  long donantesRegistrados,
  long entidadesAliadas
) {}
