package ar.edu.utn.frba.ddsi.notificaciones.dto;


public record DestinatarioDTO(
  DestinatarioIdDTO destinatarioId,
  String alias,
  MedioContactoDTO medioContacto
) {}
