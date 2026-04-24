package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class NecesidadExtraordinariaEstrategia implements TipoNecesidadEstrategia {

  // private TipoDeEvento tipoDeEvento; posible solucion

  @Override
  public boolean estaSatisfecha() {
    return true;
  }

  @Override
  public Periodo getPeriodo() {
    return null;
  }
}
