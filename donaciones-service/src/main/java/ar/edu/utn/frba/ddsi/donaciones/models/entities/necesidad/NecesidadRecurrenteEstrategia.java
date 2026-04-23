package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad;

public class NecesidadRecurrenteEstrategia implements TipoNecesidadEstrategia{
  private Periodo periodo;

  @Override
  public boolean estaSatisfecha() {
    return true;
  }
}
