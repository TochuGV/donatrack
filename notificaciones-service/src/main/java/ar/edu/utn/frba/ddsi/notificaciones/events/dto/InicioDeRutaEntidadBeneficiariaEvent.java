package ar.edu.utn.frba.ddsi.notificaciones.events.dto;

public record InicioDeRutaEntidadBeneficiariaEvent(
  String alias,
  MedioContactoEvent medioContacto,
  String enlaceSeguimiento
) {}
