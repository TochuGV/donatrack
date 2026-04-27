package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class NecesidadRecurrenteEstrategia implements TipoNecesidadEstrategia {
  private Periodo periodo;

  @Override
  public boolean estaSatisfecha() {
    return true;
  }

  @Override
  public String getClave() {
    return periodo.toString();
  }

}
