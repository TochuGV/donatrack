package ar.edu.utn.frba.ddsi.logistica.events.dto;

import java.util.List;

public record InicioDeRutaEntidadBeneficiariaEvent(
  String alias,
  MedioContactoEvent medioContacto,
  List<DonacionEvent> donaciones,
  String enlaceSeguimiento
) {}
