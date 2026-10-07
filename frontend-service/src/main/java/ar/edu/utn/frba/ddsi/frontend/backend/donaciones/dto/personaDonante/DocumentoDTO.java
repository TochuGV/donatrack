package ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaDonante;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record DocumentoDTO(
    @NotBlank(message = "Se debe especificar el tipo de documento")
    @Pattern(regexp = "^(DNI|CUIT|OTRO)$",
      message = "El tipo de documento enviado no es válido")
    String tipo,
    @NotBlank(message = "Se debe especificar el valor del documento")
    String numero
) {
}