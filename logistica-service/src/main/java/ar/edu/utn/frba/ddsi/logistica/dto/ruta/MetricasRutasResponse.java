package ar.edu.utn.frba.ddsi.logistica.dto.ruta;

public record MetricasRutasResponse(
    long rutasGeneradasHoy,
    long enProceso,
    long finalizadas,
    long solicitudesPendientes
) {}
