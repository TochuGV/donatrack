package ar.edu.utn.frba.ddsi.logistica.events.dto;

public record DireccionEvent(
  String calle,
  Integer altura,
  String ciudad,
  String provincia
) {}
