package ar.edu.utn.frba.ddsi.notificaciones.events.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DonacionAsignadaDonanteEvent(
  String alias,
  MedioContactoEvent medioContacto,
  String razonSocialEntidad
) {}
