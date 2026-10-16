package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion;

public record MetricasDonacionesResponse(
    long totalPeriodo,
    long entregadas,
    long enDeposito,
    long vencidas,
    double porcentajeEntregadas
) {}
