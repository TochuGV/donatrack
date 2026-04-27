package ar.edu.utn.frba.ddsi.donaciones.utils.filtros;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.SubCategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import lombok.Getter;

@Getter
public class FiltrosDonacion {
  private final Long idDonante;
  private final EstadoDonacion estadoDonacion;
  private final SubCategoria subCategoria;

  public FiltrosDonacion(Long idDonante, EstadoDonacion estado, EstadoDonacion estadoDonacion, SubCategoria subCategoria) {
    this.idDonante = idDonante;
    this.estadoDonacion = estadoDonacion;
    this.subCategoria = subCategoria;
  }
}
