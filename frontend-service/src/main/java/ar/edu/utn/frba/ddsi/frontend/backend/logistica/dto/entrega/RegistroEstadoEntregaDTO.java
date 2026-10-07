package ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.entrega;

import java.time.LocalDateTime;

public record RegistroEstadoEntregaDTO(
    String estadoEntrega,
    LocalDateTime fechaInicio,
    LocalDateTime fechaFin,
    String motivo
) {}
