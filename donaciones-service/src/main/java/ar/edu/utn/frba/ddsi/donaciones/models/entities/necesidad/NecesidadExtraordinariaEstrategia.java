package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad;

public class NecesidadExtraordinariaEstrategia implements TipoNecesidadEstrategia{

  @Override
  public boolean estaSatisfecha() {
    return true;
  }
}
