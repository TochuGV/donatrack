package ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.common;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record VinculoUsuarioRequest(
        @NotNull(message = "El usuario es obligatorio")
        Long usuarioId,

        @NotBlank(message = "El nombre de usuario es obligatorio")
        String nombre,

        @NotBlank(message = "La contraseña es obligatoria")
        String contrasenia
) {
}

// TODO: Ver método 'toString()' para esconder la contraseña
