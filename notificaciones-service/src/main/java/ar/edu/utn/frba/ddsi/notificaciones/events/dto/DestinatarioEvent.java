package ar.edu.utn.frba.ddsi.notificaciones.events.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DestinatarioEvent (
  Long id,
  String tipoDestinatario,
  String alias,
  MedioContactoEvent medioContacto
) {}