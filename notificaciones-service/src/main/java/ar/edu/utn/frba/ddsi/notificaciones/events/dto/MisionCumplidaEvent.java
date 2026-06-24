package ar.edu.utn.frba.ddsi.notificaciones.events.dto;

public record MisionCumplidaEvent(
  String alias,
  MedioContactoEvent medioContacto,
  String nombreMision
) {}