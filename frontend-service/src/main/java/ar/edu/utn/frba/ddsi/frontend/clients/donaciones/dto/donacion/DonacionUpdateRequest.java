package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion;

import jakarta.validation.constraints.Pattern;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record DonacionUpdateRequest(
    @Pattern(regexp = "^(EN_DEPOSITO|ASIGNACION_REALIZADA|LISTA_PARA_ENTREGAR|EN_TRASLADO|ENTREGADA|ENTREGA_FALLIDA|VENCIDA)$", message = "El estado enviado no es válido")
    String nuevoEstado,
    String motivo,
    String urlFoto
) {}
