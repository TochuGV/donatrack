package ar.edu.utn.frba.ddsi.notificaciones.events.dto;

public record ComprobanteEntregaEvent(
  String fecha,
  String hora,
  CamionEvent camion
) {}
