package ar.edu.utn.frba.ddsi.donaciones.events.dto;

public record DestinatarioEvent(
  String alias,
  MedioContactoEvent medioContacto
) {}
