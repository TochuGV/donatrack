package ar.edu.utn.frba.ddsi.logistica.events.dto;

import java.util.List;

public record PersonaEvent(
  String alias,
  MedioContactoEvent medioContacto,
  List<DonacionEvent> donaciones
) {
}
