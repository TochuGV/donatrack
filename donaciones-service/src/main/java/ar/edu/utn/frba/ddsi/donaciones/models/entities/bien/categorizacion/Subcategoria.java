package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion;

import lombok.Getter;
import lombok.Setter;

@Getter
public class Subcategoria {
  @Setter
  private Long id;
  private final String nombre;
  private final Categoria categoria;
  private final UnidadDeMedida unidadDeMedida;

  public Subcategoria(String nombre, Categoria categoria, UnidadDeMedida unidadDeMedida) {
    this.nombre = nombre;
    this.categoria = categoria;
    this.unidadDeMedida = unidadDeMedida;
  }
}
