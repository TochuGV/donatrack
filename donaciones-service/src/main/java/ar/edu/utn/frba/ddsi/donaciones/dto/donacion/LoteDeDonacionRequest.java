package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record LoteDeDonacionRequest(
  @NotBlank(message = "Se debe especificar una descripcion")
  String descripcion,

  Long idDonanteHumano,
  Long idDonanteJuridico,

  @NotNull(message = "Se debe especificar una lista de Bienes")
  @Valid
  List<ItemBienDTO> bienes
) {}
