package ar.edu.utn.frba.ddsi.incentivos.events.dto;

public record MisionCumplidaEvent(
  String alias,
  MedioContactoEvent medioContacto,
  String nombreMision
) {}