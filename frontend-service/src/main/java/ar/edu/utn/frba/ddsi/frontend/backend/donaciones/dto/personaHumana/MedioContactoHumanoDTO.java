package ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaHumana;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MedioContactoHumanoDTO(
    @NotBlank(message = "Se debe especificar el tipo de medio de contacto")
    String tipo,
    @NotBlank(message = "Se debe especificar el valor de medio de contacto")
    String valor,
    @NotNull(message = "Se debe indicar si el medio de contacto es preferido o no")
    boolean esPreferido
) {}