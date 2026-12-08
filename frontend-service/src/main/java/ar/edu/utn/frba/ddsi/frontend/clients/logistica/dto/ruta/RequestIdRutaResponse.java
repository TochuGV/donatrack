package ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.ruta;

import java.time.LocalDateTime;

public record RequestIdRutaResponse(
  String requestId,
  String estadoActual,
  LocalDateTime fechaConsulta
//  LocalDateTime fechaRealizacion
) {}
