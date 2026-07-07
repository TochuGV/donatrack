package ar.edu.utn.frba.ddsi.notificaciones.events.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ComprobanteEntregaEvent(
  String fecha,
  String hora,
  CamionEvent camion
) {}
