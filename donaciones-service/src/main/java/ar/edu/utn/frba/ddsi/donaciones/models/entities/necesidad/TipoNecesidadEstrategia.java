package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadUpdateRequest;

public interface TipoNecesidadEstrategia {
  public boolean estaSatisfecha();

  public String getClave();

  public void update(NecesidadUpdateRequest request);
}
