package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

public class CondicionUsado implements CondicionDeEstado {
  private Estado estado;

  @Override
  public boolean verificarEstado() {
    return estado != Estado.ROTO;
  }

  @Override
  public String obtenerClaveDeAgrupacion(){
    return estado.name();
  }
}
