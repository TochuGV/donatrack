package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadUpdateRequest;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class NecesidadExtraordinariaEstrategia implements TipoNecesidadEstrategia {

  private TipoDeEvento tipoDeEvento;

  @Override
  public boolean estaSatisfecha() {
    return true;
  }

  @Override
  public String getClave() {
    return tipoDeEvento.toString();
  }

  //@Override
  //public void updatePeriodo(Periodo periodo) {}

  @Override
  public void update(NecesidadUpdateRequest request) {
    this.tipoDeEvento = request.evento();
  }
}
