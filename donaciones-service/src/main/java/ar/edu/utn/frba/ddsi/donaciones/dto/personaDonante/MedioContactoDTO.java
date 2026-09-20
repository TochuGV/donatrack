package ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante;

import jakarta.validation.constraints.NotBlank;

public record MedioContactoDTO(
    @NotBlank(message = "Se debe especificar el tipo de medio de contacto")
    String tipo,
    @NotBlank(message = "Se debe especificar el valor del medio de contacto")
    String valor
) {
}
