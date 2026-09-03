package ar.edu.utn.frba.ddsi.logistica.events.dto;

public record EntregaEvent(
  String id,
  DireccionEvent destino
) {}
