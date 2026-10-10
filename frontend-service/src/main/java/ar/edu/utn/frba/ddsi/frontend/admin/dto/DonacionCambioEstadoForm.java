package ar.edu.utn.frba.ddsi.frontend.admin.dto;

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
  public DonacionCambioEstadoForm(Long donacionId, String nuevoEstado, String motivo) {
    this(donacionId, nuevoEstado, motivo, null);
  }
}
