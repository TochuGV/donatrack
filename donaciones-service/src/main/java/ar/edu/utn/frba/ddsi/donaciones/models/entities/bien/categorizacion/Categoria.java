package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion;

import lombok.Getter;
import lombok.Setter;

@Getter
public class Categoria {
  @Setter
  private Long id;
  private final String nombre;
  private final TipoDeProducto tipoDeProducto;

  public Categoria(String nombre, TipoDeProducto tipoDeProducto) {
    this.nombre = nombre;
    this.tipoDeProducto = tipoDeProducto;
  }
}
