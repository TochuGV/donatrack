package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaDonante;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record DocumentoDTO(
    @NotBlank(message = "Se debe especificar el tipo de documento")
    @Pattern(regexp = "^(DNI|CUIT|OTRO)$",
      message = "El tipo de documento enviado no es válido")
    String tipo,
    @NotBlank(message = "Se debe especificar el valor del documento")
    String numero
) {
  @JsonIgnore
  @AssertTrue(message = "El número de documento no tiene un formato válido para el tipo seleccionado")
  public boolean isNumeroValidoParaTipo() {
    if (tipo == null || tipo.isBlank() || numero == null || numero.isBlank()) {
      return true;
    }
    String tipoNorm = tipo.trim().toUpperCase();
    String numeroNorm = numero.trim().replaceAll("[.\\-\\s]", "");
    if ("DNI".equals(tipoNorm)) {
      return numeroNorm.matches("^\\d{1,9}$");
    }
    if ("CUIT".equals(tipoNorm)) {
      return numeroNorm.matches("^\\d{11}$");
    }
    return true;
  }
}