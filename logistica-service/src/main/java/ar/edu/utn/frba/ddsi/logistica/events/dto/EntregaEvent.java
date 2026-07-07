package ar.edu.utn.frba.ddsi.logistica.events.dto;

public record EntregaEvent(
  Long id,
  DireccionEvent destino
) {}
