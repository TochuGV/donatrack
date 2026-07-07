package ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI;

import java.util.List;

public record RoutingRequest(
    String requestId,
    TimeWindowDTO timeWindow,
    WarehouseDTO warehouse,
    List<DeliveryDTO> deliveries,
    List<TruckDTO> trucks
) {
}
