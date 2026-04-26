package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.ItemBienDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.impl.DonacionServiceImpl;
import ar.edu.utn.frba.ddsi.donaciones.utils.ClaveAgrupacion;
import lombok.Getter;

public class ItemBien {
  private Bien bien;

  @Getter
  private Integer cantidad;

  public ClaveAgrupacion conseguirClaveAgrupacion(){
    return bien.obtenerClaveAgrupacion();
  }

  public SubCategoria conseguirSubcategoria(){
    return bien.getSubCategoria();
  }

  public String conseguirDescripcion(){
    return bien.getDescripcion();
  }
}
