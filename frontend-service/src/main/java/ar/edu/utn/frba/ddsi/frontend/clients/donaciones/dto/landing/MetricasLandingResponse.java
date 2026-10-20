package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.landing;

import java.util.List;

public record MetricasLandingResponse(
  long donacionesUltimoAnio,
  long donantesRegistrados,
  long entidadesAliadas,
  List<DonacionImpactoResponse> donacionesDestacadas
) {}
