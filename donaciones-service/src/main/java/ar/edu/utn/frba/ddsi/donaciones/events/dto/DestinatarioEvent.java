package ar.edu.utn.frba.ddsi.donaciones.events.dto;

public record DestinatarioEvent(
  Long id,
  String tipoDestinatario,
  String alias,
  MedioContactoEvent medioContacto
) {}
