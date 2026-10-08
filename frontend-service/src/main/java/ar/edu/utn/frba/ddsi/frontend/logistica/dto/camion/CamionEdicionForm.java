package ar.edu.utn.frba.ddsi.frontend.logistica.dto.camion;

import jakarta.validation.constraints.NotBlank;

/**
 * Formulario de entrada para actualizar el chofer y disponibilidad de un camión existente.
 */
public record CamionEdicionForm(
    @NotBlank(message = "El nombre del chofer es obligatorio")
    String choferNombre,
    @NotBlank(message = "El apellido del chofer es obligatorio")
    String choferApellido,
    Boolean disponible
) {}
