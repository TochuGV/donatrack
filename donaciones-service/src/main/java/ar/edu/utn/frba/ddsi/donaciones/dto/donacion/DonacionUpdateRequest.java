package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DonacionUpdateRequest( //FIXME: Sin usos, borrar?
  @NotNull(message = "Se debe especificar una cantidad")
  Integer cantidadCorregida,
  @NotBlank(message = "Se debe especificar una descripcion")
  String nuevaDescripcion
) {}
