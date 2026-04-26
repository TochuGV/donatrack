package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.condiciones;

import lombok.Getter;

public class CondicionUsado implements CondicionDeEstado {
  @Getter
  private Estado estado;

  @Override
  public boolean verificarEstado() {
    return estado != Estado.ROTO;
  }

  @Override
  public String obtenerCondicionAgrupacion(){
    return estado.name();
  }
}
