package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.UnidadDeMedida;
import ar.edu.utn.frba.ddsi.donaciones.utils.ClaveAgrupacion;
import lombok.Getter;
@Getter
public class ItemBien {
  private Bien bien;

  private Integer cantidad;
  private UnidadDeMedida unidadDeMedida;

  public ClaveAgrupacion obtenerClaveAgrupacion(){
    return bien.obtenerClaveAgrupacion();
  }

  public Subcategoria obtenerSubcategoria(){
    return bien.getSubcategoria();
  }

  public String obtenerDescripcion(){
    return bien.getDescripcion();
  }

  public ItemBien(Bien bien, Integer cantidad, UnidadDeMedida unidadDeMedida){
    this.bien = bien;
    this.cantidad = cantidad;
    this.unidadDeMedida = unidadDeMedida;
  }
}
