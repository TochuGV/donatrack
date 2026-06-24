package ar.edu.utn.frba.ddsi.incentivos.events.dto;

public record CategoriaCambiadaEvent(
  String alias,
  MedioContactoEvent medioContacto,
  String nombreNuevaCategoria
) {}