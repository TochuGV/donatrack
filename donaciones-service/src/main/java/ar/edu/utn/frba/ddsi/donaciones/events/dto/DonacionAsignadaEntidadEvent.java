package ar.edu.utn.frba.ddsi.donaciones.events.dto;

public record DonacionAsignadaEntidadEvent(
  DestinatarioEvent destinatario,
  String descripcionNecesidad
) {}
