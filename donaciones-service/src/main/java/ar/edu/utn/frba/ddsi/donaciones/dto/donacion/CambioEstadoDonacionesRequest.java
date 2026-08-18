package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.util.List;

public record CambioEstadoDonacionesRequest(
    @NotNull(message = "Se debe indicar ids de donaciones")
    List<Long> donacionesIds,
    @NotBlank(message = "El estado no puede estar vacío")
    @Pattern(regexp = "^(EN_DEPOSITO|ASIGNACION_REALIZADA|LISTA_PARA_ENTREGAR|EN_TRASLADO|ENTREGADA|ENTREGA_FALLIDA|VENCIDA)$",
        message = "El estado enviado no es válido")
    String nuevoEstado,
    @NotBlank(message = "Se debe especificar el motivo")
    String motivo
) {
}
