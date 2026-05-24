package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CambiarEstadoDonacionRequest(
    @NotBlank(message = "El estado no puede estar vacío")
    @Pattern(regexp = "^(EN_DEPOSITO|ASIGNACION_REALIZADA|LISTA_PARA_ENTREGAR|EN_TRASLADO|ENTREGADA|ENTREGA_FALLIDA|VENCIDA)$",
        message = "El estado enviado no es válido")
    String nuevoEstado,
    @NotBlank(message = "Se debe especificar el motivo")
    String motivo
) {
}
