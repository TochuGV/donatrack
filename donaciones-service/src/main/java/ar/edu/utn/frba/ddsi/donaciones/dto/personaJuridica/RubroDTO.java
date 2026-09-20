package ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica;

import jakarta.validation.constraints.NotBlank;

public record RubroDTO(
  @NotBlank(message = "Se debe especificar el nombre del rubro")
  String nombre,
  @NotBlank(message = "Se debe especificar la descripcion del rubro")
  String descripcion
) {
}
