package ar.edu.utn.frba.ddsi.logistica.dto.ruta;

import java.time.LocalDateTime;

public record RequestIdRutaResponse(
  String requestId,
  boolean pendiente,
  LocalDateTime fechaConsulta,
  LocalDateTime fechaRealizacion
) {}
