package ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.medida;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record MedidaDTO(
  @Positive(message = "El valor debe ser mayor a cero")
  Double valor,
  String unidad // Se asocia al enum de unidades
) {}