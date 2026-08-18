package ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI;

import java.time.LocalDateTime;

public record PollingResponse(
    String requestId,
    String status,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    RoutingResponse.Data result,
    RoutingResponse.Error error
) {
}
