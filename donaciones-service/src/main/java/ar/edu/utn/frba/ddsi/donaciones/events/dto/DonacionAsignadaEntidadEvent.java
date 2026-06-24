package ar.edu.utn.frba.ddsi.donaciones.events.dto;

public record DonacionAsignadaEntidadEvent(
  String alias,
  MedioContactoEvent medioContacto,
  String descripcionNecesidad
) {}
