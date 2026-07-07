package ar.edu.utn.frba.ddsi.notificaciones.events.dto;

public record InicioDeRutaDonanteEvent(
  String alias,
  MedioContactoEvent medioContacto,
  String enlaceSeguimiento
) {}
