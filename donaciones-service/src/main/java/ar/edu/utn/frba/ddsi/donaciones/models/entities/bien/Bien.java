package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

import lombok.Getter;

public class Bien {
  @Getter
  private String descripcion;
  @Getter
  private SubCategoria subCategoria;

  private String foto;
  @Getter
  private CondicionDeEstado condicionDeEstado;

  public boolean estaApto(){
    return condicionDeEstado.verificarEstado();
  }

  public String obtenerClaveAgrupacion() {
    return condicionDeEstado.obtenerClaveDeAgrupacion();
  }
}

