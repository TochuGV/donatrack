package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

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

  public String obtenerClaveAgrupacion() {
    return condicionDeEstado.obtenerClaveDeAgrupacion();
  }
}

