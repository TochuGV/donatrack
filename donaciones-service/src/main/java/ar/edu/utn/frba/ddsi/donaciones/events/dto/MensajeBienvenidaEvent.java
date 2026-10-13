package ar.edu.utn.frba.ddsi.donaciones.events.dto;

import jakarta.validation.constraints.NotBlank;

public record MensajeBienvenidaEvent(
  DestinatarioEvent destinatario,
  String nombre,
  String contrasenia
) {}
