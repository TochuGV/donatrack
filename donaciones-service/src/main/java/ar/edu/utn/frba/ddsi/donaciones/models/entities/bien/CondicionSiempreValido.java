package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

public class CondicionSiempreValido implements CondicionDeEstado{
  @Override
  public boolean verificarEstado(){
    return true;
  }

  @Override
  public String obtenerClaveDeAgrupacion(){
    return null;
  }
}
