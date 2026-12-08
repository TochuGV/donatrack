package ar.edu.utn.frba.ddsi.logistica.events.dto;

public record DestinatarioEvent(
  Long id,
  String tipoDestinatario,
  String alias,
  MedioContactoEvent medioContacto
) {}
