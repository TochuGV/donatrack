package ar.edu.utn.frba.ddsi.notificaciones.events.dto.logistica;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EntregaEvent(
  String id,
  DireccionEvent destino
) {}
