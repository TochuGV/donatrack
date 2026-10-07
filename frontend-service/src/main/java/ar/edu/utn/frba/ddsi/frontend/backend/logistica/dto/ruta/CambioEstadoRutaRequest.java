package ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.ruta;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CambioEstadoRutaRequest(
    @NotBlank(message = "El estado no puede estar vacío")
    @Pattern(regexp = "^(EN_PROCESO|FINALIZADA)$",
        message = "El estado enviado no es válido")
    String nuevoEstado
) {}
