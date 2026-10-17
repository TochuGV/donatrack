package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.enums;

import lombok.Getter;

public enum UnidadDeMedida {
  CENTIMETROS("cm"),
  CENTIMETRO_CUB("cm³"),
  KILOGRAMOS("kg"),
  LITROS("L");

  @Getter
  private final String etiqueta;

  UnidadDeMedida(String etiqueta) { this.etiqueta = etiqueta; }
}
