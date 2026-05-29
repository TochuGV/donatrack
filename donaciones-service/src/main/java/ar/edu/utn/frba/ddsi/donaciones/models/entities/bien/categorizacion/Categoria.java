package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion;

import lombok.Getter;

@Getter
public class Categoria {
  private Long id;
  private final String nombre;
  private final TipoDeProducto tipoDeProducto;

  public Categoria(String nombre, TipoDeProducto tipoDeProducto) {
    this.nombre = nombre;
    this.tipoDeProducto = tipoDeProducto;
  }
}
