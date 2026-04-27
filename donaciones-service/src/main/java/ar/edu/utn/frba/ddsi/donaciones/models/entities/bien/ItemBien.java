package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

import lombok.Getter;

@Getter
public class ItemBien {
  private Bien bien;
  private Integer cantidad;

  public SubCategoria obtenerSubcategoria() {
    return bien.getSubCategoria();
  }
}
