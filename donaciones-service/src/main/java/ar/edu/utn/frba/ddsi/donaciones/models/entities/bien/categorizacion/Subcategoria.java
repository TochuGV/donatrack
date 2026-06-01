package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion;

import lombok.Getter;
import lombok.Setter;

@Getter
public class Subcategoria {
  @Setter
  private Long id;
  private final String nombre;
  private final Categoria categoria;

  public Subcategoria(String nombre, Categoria categoria) {
    this.nombre = nombre;
    this.categoria = categoria;
  }
}
