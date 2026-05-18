package ar.edu.utn.frba.ddsi.donaciones.utils.filtros;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import lombok.Getter;

@Getter
public class FiltrosDonacion {
  private final Long idDonante;
  private final EstadoDonacion estadoDonacion;
  private final Subcategoria subCategoria;

  public FiltrosDonacion(Long idDonante, EstadoDonacion estado, EstadoDonacion estadoDonacion, Subcategoria subCategoria) {
    this.idDonante = idDonante;
    this.estadoDonacion = estadoDonacion;
    this.subCategoria = subCategoria;
  }
}
