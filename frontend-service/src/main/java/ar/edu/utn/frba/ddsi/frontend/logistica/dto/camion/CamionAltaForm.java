package ar.edu.utn.frba.ddsi.frontend.logistica.dto.camion;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

/**
 * Formulario de entrada para registrar un nuevo camión en la flota.
 */
public record CamionAltaForm(
    @NotBlank(message = "La patente es obligatoria")
    @Pattern(
        regexp = "^[A-Za-z]{2}\\s?[0-9]{3}\\s?[A-Za-z]{2}$|^[A-Za-z]{3}\\s?[0-9]{3}$",
        message = "El formato de la patente debe ser válido (ej. AB123CD o ABC123)"
    )
    String patente,

    @NotBlank(message = "El nombre del chofer es obligatorio")
    String choferNombre,

    @NotBlank(message = "El apellido del chofer es obligatorio")
    String choferApellido,

    @NotNull(message = "La capacidad en volumen es obligatoria")
    @Positive(message = "El volumen debe ser mayor a cero")
    Double volumen,

    @NotNull(message = "La capacidad de carga es obligatoria")
    @Positive(message = "La capacidad de carga debe ser mayor a cero")
    Double carga,

    @NotNull(message = "La altura es obligatoria")
    @Positive(message = "La altura debe ser mayor a cero")
    Double altura
) {}
