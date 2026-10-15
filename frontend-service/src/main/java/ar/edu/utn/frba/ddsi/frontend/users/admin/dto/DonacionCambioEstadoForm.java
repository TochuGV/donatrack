package ar.edu.utn.frba.ddsi.frontend.users.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DonacionCambioEstadoForm(
    @NotNull(message = "El identificador de la donación es requerido")
    Long donacionId,

    @NotBlank(message = "Debe seleccionar un nuevo estado")
    String nuevoEstado,

    String motivo,

    String returnUrl
) {
}
