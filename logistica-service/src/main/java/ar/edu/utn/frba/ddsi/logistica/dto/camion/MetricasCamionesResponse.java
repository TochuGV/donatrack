package ar.edu.utn.frba.ddsi.logistica.dto.camion;

public record MetricasCamionesResponse(
    long totalCamiones,
    long disponibles,
    long enRuta,
    double capacidadCargaTotal,
    double capacidadVolumenTotal
) {}
