package ar.edu.utn.frba.ddsi.incentivos.events.dto;

public record DestinatarioEvent(
  Long id,
  String tipoDestinatario,
  String alias,
  MedioContactoEvent medioContacto
) {}
