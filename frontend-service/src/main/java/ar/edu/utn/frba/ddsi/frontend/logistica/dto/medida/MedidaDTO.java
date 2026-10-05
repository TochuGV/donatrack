package ar.edu.utn.frba.ddsi.frontend.logistica.dto.medida;

public record MedidaDTO(
    Double valor,
    String unidad // Se asocia al enum de unidades
) {}
