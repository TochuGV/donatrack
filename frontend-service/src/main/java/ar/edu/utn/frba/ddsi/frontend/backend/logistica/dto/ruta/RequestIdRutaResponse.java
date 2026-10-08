package ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.ruta;

import java.time.LocalDateTime;

public record RequestIdRutaResponse(
  String requestId,
  String estadoActual,
  LocalDateTime fechaConsulta
//  LocalDateTime fechaRealizacion
) {}
