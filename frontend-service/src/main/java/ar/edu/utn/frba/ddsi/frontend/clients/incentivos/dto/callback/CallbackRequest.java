package ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.callback;

import jakarta.validation.constraints.NotBlank;

public record CallbackRequest(
    @NotBlank(message = "Se debe especificar un estado")
    String estado,
    @NotBlank(message = "Se debe especificar un detalle")
    String detalle,
    @NotBlank(message = "Se debe especificar una fecha")
    String fecha
) {}
