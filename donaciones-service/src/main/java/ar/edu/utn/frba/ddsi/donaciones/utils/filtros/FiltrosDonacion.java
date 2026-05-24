package ar.edu.utn.frba.ddsi.donaciones.utils.filtros;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import lombok.Getter;

@Getter
public class FiltrosDonacion {
  private final Long idDonante;
  private final EstadoDonacion estadoDonacion;
  private final Subcategoria subCategoria;
  private final Long idNecesidad;
  private final EntidadBeneficiaria entidadBeneficiaria;
  public FiltrosDonacion(Long idDonante, EstadoDonacion estadoDonacion, Subcategoria subCategoria, Long idNecesidad, EntidadBeneficiaria entidad) {
    this.idDonante = idDonante;
    this.estadoDonacion = estadoDonacion;
    this.subCategoria = subCategoria;
    this.idNecesidad = idNecesidad;
    this.entidadBeneficiaria = entidad;
  }
}
