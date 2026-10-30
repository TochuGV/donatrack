package ar.edu.utn.frba.ddsi.donaciones.events.dto;

public record FilaImportacionEvent(
  String tipoPersona,
  String tipoDoc,
  String documento,
  String nombreRazonSocial,
  String email,
  String telefono
) {}
