package ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.camion;

import jakarta.validation.constraints.NotBlank;

public record CamionEdicionForm(
    @NotBlank(message = "El nombre del chofer es obligatorio")
    String choferNombre,
    @NotBlank(message = "El apellido del chofer es obligatorio")
    String choferApellido,
    Boolean disponible
) {}
