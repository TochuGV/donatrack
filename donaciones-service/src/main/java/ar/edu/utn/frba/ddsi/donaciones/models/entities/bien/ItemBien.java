package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.utils.ClaveAgrupacion;
import lombok.Getter;

public class ItemBien {
  private Bien bien;
  @Getter
  private Integer cantidad;

  public ClaveAgrupacion obtenerClaveAgrupacion(){
    return bien.obtenerClaveAgrupacion();
  }

  public Subcategoria obtenerSubcategoria(){
    return bien.getSubcategoria();
  }

  public String obtenerDescripcion(){
    return bien.getDescripcion();
  }
}
