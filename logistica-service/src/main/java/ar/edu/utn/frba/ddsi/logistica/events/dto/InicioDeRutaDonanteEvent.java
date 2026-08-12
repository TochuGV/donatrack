package ar.edu.utn.frba.ddsi.logistica.events.dto;

import java.util.List;

public record InicioDeRutaDonanteEvent(
  DestinatarioEvent destinatario,
  List<DonacionEvent> donaciones,
  String enlaceSeguimiento
) {}
