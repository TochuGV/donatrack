package ar.edu.utn.frba.ddsi.incentivos.events.dto;

public record MisionCumplidaEvent(
  DestinatarioEvent destinatario,
  String nombreMision
) {}