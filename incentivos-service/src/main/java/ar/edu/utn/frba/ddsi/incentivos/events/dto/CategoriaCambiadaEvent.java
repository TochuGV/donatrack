package ar.edu.utn.frba.ddsi.incentivos.events.dto;

public record CategoriaCambiadaEvent(
  DestinatarioEvent destinatario,
  String nombreNuevaCategoria
) {}