package ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.ruta;

public record MetricasRutasResponse(
    long rutasGeneradasHoy,
    long enProceso,
    long finalizadas,
    long solicitudesPendientes
) {}
