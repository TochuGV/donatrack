package ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante;

import jakarta.validation.constraints.NotBlank;

public record DocumentoDTO(
    @NotBlank(message = "Se debe especificar el tipo de documento")
    String tipo,
    @NotBlank(message = "Se debe especificar el valor del documento")
    String numero
) {
}