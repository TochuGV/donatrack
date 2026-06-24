package ar.edu.utn.frba.ddsi.notificaciones.events.dto;

public record CategoriaCambiadaEvent(
  String alias,
  MedioContactoEvent medioContacto,
  String nombreNuevaCategoria
) {}