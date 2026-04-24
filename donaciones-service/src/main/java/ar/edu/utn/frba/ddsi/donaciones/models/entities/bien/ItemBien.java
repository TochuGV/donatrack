package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

import ar.edu.utn.frba.ddsi.donaciones.services.impl.DonacionServiceImpl;
import lombok.Getter;

public class ItemBien {
  private Bien bien;

  @Getter
  private Integer cantidad;


  public DonacionServiceImpl.ClaveAgrupacion conseguirClaveAgrupacion(){
    return new DonacionServiceImpl.ClaveAgrupacion(
      bien.getSubCategoria(), bien.obtenerClaveAgrupacion()
    );
  }

  public SubCategoria conseguirSubcategoria(){
    return bien.getSubCategoria();
  }

  public String conseguirDescripcion(){
    return bien.getDescripcion();
  }
}
