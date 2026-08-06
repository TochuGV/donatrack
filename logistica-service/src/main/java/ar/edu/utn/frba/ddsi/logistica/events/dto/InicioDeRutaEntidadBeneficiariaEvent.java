package ar.edu.utn.frba.ddsi.logistica.events.dto;

import java.util.List;

public record InicioDeRutaEntidadBeneficiariaEvent(
  DestinatarioEvent destinatario,
  List<DonacionEvent> donaciones,
  String enlaceSeguimiento
) {}
