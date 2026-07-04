package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.medida.Unidad;
import lombok.Getter;
import lombok.Setter;

@Getter
public class Subcategoria {
  @Setter
  private Long id;
  private final String nombre;
  private final Categoria categoria;
  private final Unidad unidadDePeso; //para saber si el peso se mide con gramos o litros

  public Subcategoria(String nombre, Categoria categoria, Unidad unidadDePeso) {
    this.nombre = nombre;
    this.categoria = categoria;
    this.unidadDePeso = unidadDePeso;
  }
}
