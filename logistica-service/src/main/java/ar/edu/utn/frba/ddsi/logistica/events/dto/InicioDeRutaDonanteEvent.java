package ar.edu.utn.frba.ddsi.logistica.events.dto;

import java.util.List;

public record InicioDeRutaDonanteEvent(
  String alias,
  MedioContactoEvent medioContacto,
  List<DonacionEvent> donaciones,
  String enlaceSeguimiento
) {}
