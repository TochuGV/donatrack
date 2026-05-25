package ar.edu.utn.frba.ddsi.donaciones.utils.filtros;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import java.util.Date;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

//@NoArgsConstructor
//sugerencia, agregar NoArgsConstructor e ir agregando los campos a mano
@Setter
@Getter
public class FiltrosDonacion {
  private final Long idDonante;
  private final EstadoDonacion estadoDonacion;
  private final Subcategoria subCategoria;
  private final Long idNecesidad;
  private final EntidadBeneficiaria entidadBeneficiaria;
  private final Date fechaAntes;
  private final Date fechaDespues;
  public FiltrosDonacion(Long idDonante, EstadoDonacion estadoDonacion, Subcategoria subCategoria, Long idNecesidad, EntidadBeneficiaria entidad, Date fechaAntes, Date fechaDespues) {
    this.idDonante = idDonante;
    this.estadoDonacion = estadoDonacion;
    this.subCategoria = subCategoria;
    this.idNecesidad = idNecesidad;
    this.entidadBeneficiaria = entidad;
    this.fechaAntes = fechaAntes;
    this.fechaDespues = fechaDespues;
  }
}
