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
@NoArgsConstructor
public class FiltrosDonacion {
  private Long idDonanteHumano;
  private Long idDonanteJuridico;
  private EstadoDonacion estadoDonacion;
  private Long idSubcategoria;
  private Long idNecesidad;
  private Long idEntidad;
  private LocalDate desde;
  private LocalDate hasta;
  public FiltrosDonacion(Long idDonanteHumano, Long idDonanteJuridico, EstadoDonacion estadoDonacion, Long idSubcategoria, Long idNecesidad, Long idEntidad, LocalDate desde, LocalDate hasta) {
    this.idDonanteHumano = idDonanteHumano;
    this.idDonanteJuridico = idDonanteJuridico;
    this.estadoDonacion = estadoDonacion;
    this.idSubcategoria = idSubcategoria;
    this.idNecesidad = idNecesidad;
    this.idEntidad = idEntidad;
    this.desde = desde;
    this.hasta = hasta;
  }
}
