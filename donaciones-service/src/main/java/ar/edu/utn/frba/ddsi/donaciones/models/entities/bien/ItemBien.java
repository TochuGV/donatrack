package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medida.Medida;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medida.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.utils.ClaveAgrupacion;
import lombok.Getter;
@Getter
public class ItemBien {
  private Bien bien;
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

  public ItemBien(Bien bien, Integer cantidad){
    this.bien = bien;
    this.cantidad = cantidad;
  }
}
