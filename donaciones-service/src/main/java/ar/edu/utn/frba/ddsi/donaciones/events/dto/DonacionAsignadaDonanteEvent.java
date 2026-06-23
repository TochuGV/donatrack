package ar.edu.utn.frba.ddsi.donaciones.events.dto;

public record DonacionAsignadaDonanteEvent(
  String alias,
  MedioContactoEvent medioContacto,
  String razonSocialEntidad
) {}
