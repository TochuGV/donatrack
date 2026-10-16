package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaDonante;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record MedioContactoDTO(
    @NotBlank(message = "Se debe especificar el tipo de medio de contacto")
    @Pattern(regexp = "^(WHATSAPP|CORREO|SMS)$",
      message = "El tipo de medio de contacto enviado no es válido")
    String tipo,
    @NotBlank(message = "Se debe especificar el valor del medio de contacto")
    String valor
) {
}
