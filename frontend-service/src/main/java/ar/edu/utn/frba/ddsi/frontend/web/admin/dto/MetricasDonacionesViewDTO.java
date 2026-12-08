package ar.edu.utn.frba.ddsi.frontend.web.admin.dto;

public record MetricasDonacionesViewDTO(
    long totalPeriodo,
    long entregadas,
    long enDeposito,
    long vencidas,
    String porcentajeEntregadas
) {}
