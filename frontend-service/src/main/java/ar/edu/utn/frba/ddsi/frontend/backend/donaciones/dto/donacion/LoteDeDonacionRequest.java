package ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record LoteDeDonacionRequest(
  @NotBlank(message = "Se debe especificar una descripcion")
  String descripcion,

  Long idDonanteHumano,
  Long idDonanteJuridico,

  @NotNull(message = "Se debe especificar una lista de bienes")
  @Valid
  List<ItemBienDTO> bienes
) {
  @AssertTrue(message = "Se debe especificar 'idDonanteHumano' o 'idDonanteJuridico', pero no ambos ni ninguno.")
  public boolean isDonanteValido() {
    return (idDonanteHumano != null) ^ (idDonanteJuridico != null); // El operador ^ es XOR
  }
}
