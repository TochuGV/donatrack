package ar.edu.utn.frba.ddsi.logistica.events.dto;

public record ComprobanteEntregaEvent(
  String fecha,
  String hora,
  CamionEvent camion
) {}
