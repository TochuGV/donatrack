package ar.edu.utn.frba.ddsi.incentivos.events.dto;

public record DestinatarioEvent(
  String alias,
  MedioContactoEvent medioContacto
) {}
