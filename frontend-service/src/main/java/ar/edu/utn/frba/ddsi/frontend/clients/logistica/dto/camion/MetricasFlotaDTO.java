package ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.camion;

// KPIs de la flota de logística.

public record MetricasFlotaDTO(
    int totalCamiones,
    int disponibles,
    int enRuta,
    String capacidadCargaTotalFormateada,
    String capacidadVolumenTotalFormateado
) {}
