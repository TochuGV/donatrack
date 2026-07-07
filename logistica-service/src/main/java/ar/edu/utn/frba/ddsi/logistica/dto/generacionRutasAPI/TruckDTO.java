package ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI;

public record TruckDTO(
    String truckId,
    Double weightCapacityKg, // TODO: puede fallar y deba ser Integer
    Double volumeCapacityM3
) {}
