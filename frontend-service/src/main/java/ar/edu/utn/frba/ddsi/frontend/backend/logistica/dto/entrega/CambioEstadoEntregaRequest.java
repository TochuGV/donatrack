package ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.entrega;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CambioEstadoEntregaRequest (
    @NotBlank(message = "El estado no puede estar vacío")
    @Pattern(regexp = "^(PENDIENTE|ASIGNADA|EN_TRASLADO|ENTREGADA|NO_RECIBIDA)$",
        message = "El estado enviado no es válido")
        String nuevoEstado,
    @NotBlank(message = "Se debe especificar el motivo")
    String motivo
) {}
