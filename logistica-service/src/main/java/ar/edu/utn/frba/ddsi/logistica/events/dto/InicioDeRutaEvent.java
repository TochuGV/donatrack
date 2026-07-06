package ar.edu.utn.frba.ddsi.logistica.events.dto;

import java.util.List;

public record InicioDeRutaEvent(
  List<PersonaEvent> personas,
  String urlSeguimiento
) {}
