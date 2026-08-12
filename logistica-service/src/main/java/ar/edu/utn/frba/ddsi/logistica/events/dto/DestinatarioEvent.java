package ar.edu.utn.frba.ddsi.logistica.events.dto;

public record DestinatarioEvent(
  String alias,
  MedioContactoEvent medioContacto
) {}
