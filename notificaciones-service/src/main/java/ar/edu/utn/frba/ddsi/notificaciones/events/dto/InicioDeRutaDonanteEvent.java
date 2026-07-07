package ar.edu.utn.frba.ddsi.notificaciones.events.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record InicioDeRutaDonanteEvent(
  String alias,
  MedioContactoEvent medioContacto,
  String enlaceSeguimiento
) {}
