package ar.edu.utn.frba.ddsi.frontend.clients.notificaciones.dto;


public record DestinatarioDTO(
  DestinatarioIdDTO destinatarioId,
  String alias,
  MedioContactoDTO medioContacto
) {}
