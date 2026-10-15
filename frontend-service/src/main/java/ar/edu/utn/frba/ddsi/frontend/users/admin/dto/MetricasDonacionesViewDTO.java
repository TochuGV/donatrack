package ar.edu.utn.frba.ddsi.frontend.users.admin.dto;

public record MetricasDonacionesViewDTO(
    long totalPeriodo,
    long entregadas,
    long enDeposito,
    long vencidas,
    String porcentajeEntregadas
) {}
