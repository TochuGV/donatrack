package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.condiciones;

public class CondicionSiempreValido implements CondicionDeEstado{
  @Override
  public boolean verificarEstado(){
    return true;
  }

  @Override
  public String obtenerCondicionAgrupacion(){
    return "";
  }
}
