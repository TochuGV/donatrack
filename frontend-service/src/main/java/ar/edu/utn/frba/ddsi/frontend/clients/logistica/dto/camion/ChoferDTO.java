package ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.camion;

import jakarta.validation.constraints.NotBlank;

public record ChoferDTO(
    @NotBlank(message = "Se debe especificar un nombre")
    String nombre,
    @NotBlank(message = "Se debe especificar un apellido")
    String apellido
) {}
