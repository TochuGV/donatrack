package ar.edu.utn.frba.ddsi.logistica.events.dto;

public record InicioDeRutaEntidadBeneficiariaEvent(
  String alias,
  MedioContactoEvent medioContacto,
  String enlaceSeguimiento
) {}
