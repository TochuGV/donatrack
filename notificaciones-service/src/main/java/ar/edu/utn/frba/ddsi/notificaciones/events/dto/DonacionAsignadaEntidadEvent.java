package ar.edu.utn.frba.ddsi.notificaciones.events.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DonacionAsignadaEntidadEvent(
  String alias,
  MedioContactoEvent medioContacto,
  String descripcionNecesidad
) {}
