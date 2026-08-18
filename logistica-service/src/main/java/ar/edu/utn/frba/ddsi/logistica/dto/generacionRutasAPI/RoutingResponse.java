package ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.List;

public record RoutingResponse(
    String event_id,
    String event_type,
    String request_id,
    Instant timestamp,
    Data data,     // null si es routing.failed
    Error error    // null si es routing.completed
) {
  public record Data(
      List<Route> routes,
      List<UnassignedDelivery> unassignedDeliveries
  ) {}

  public record UnassignedDelivery (
    String deliveryCode,
    String reason
  ) {}

  public record Route(
      String truckId,
      String assignedRouteId,
      Instant estimatedStartTime,
      Instant estimatedEndTime,
      double totalDistanceKm,
      int totalDurationMins,
      List<Stop> stops
  ) {}

  public record Stop(
      int stopNumber,
      String deliveryCode,
      Instant estimatedArrivalTime
  ) {}

  public record Error(
      String code,
      String message
  ) {}
}
