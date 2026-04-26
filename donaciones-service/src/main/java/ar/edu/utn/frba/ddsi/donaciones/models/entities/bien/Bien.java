package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

import ar.edu.utn.frba.ddsi.donaciones.utils.ClaveAgrupacion;
import lombok.Getter;
@Getter
public class Bien {
  private String descripcion;
  private SubCategoria subCategoria;
  private String foto;
  private CondicionDeEstado condicionDeEstado;

  public boolean estaApto(){
    return condicionDeEstado.verificarEstado();
  }

  public ClaveAgrupacion obtenerClaveAgrupacion() {
    return new ClaveAgrupacion(getSubCategoria().getIdSubCategoria(), condicionDeEstado.obtenerCondicionAgrupacion());
  }
}

