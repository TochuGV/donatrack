package ar.edu.utn.frba.ddsi.donaciones.events.dto;

public record DonanteInactivoEvent(
  String alias,
  MedioContactoEvent medioContacto
) {}
