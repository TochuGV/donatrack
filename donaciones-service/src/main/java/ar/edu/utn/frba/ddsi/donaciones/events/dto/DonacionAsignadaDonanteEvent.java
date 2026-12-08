package ar.edu.utn.frba.ddsi.donaciones.events.dto;

public record DonacionAsignadaDonanteEvent(
  DestinatarioEvent destinatario,
  String razonSocialEntidad
) {}
