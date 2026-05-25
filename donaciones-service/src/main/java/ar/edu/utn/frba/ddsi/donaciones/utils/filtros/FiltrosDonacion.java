package ar.edu.utn.frba.ddsi.donaciones.utils.filtros;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;

import java.time.LocalDate;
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
  private final LocalDate desde;
  private final LocalDate hasta;
  public FiltrosDonacion(Long idDonante, EstadoDonacion estadoDonacion, Subcategoria subCategoria, Long idNecesidad, EntidadBeneficiaria entidad, LocalDate desde, LocalDate hasta) {
    this.idDonante = idDonante;
    this.estadoDonacion = estadoDonacion;
    this.subCategoria = subCategoria;
    this.idNecesidad = idNecesidad;
    this.entidadBeneficiaria = entidad;
    this.desde = desde;
    this.hasta = hasta;
  }
}
