package ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI;

public record DeliveryDTO(
    String deliveryCode,
    Double latitude,
    Double longitude,
    String address,
    Double WeightKg,
    Double VolumeM3
) {}
