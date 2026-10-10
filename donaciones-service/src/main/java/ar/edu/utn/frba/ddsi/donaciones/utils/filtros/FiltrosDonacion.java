package ar.edu.utn.frba.ddsi.donaciones.utils.filtros;


import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;

import java.time.LocalDate;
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
  private Long idCategoria;
  private Long idSubcategoria;
  private Long idNecesidad;
  private Long idEntidad;
  private LocalDate desde;
  private LocalDate hasta;
  private String texto;

  public FiltrosDonacion(Long idDonanteHumano, Long idDonanteJuridico,
                         EstadoDonacion estadoDonacion, Long idCategoria,
                         Long idSubcategoria, Long idNecesidad, Long idEntidad,
                         LocalDate desde, LocalDate hasta) {
    this(idDonanteHumano, idDonanteJuridico, estadoDonacion, idCategoria, idSubcategoria, idNecesidad, idEntidad, desde, hasta, null);
  }

  public FiltrosDonacion(Long idDonanteHumano, Long idDonanteJuridico,
                         EstadoDonacion estadoDonacion, Long idCategoria,
                         Long idSubcategoria, Long idNecesidad, Long idEntidad,
                         LocalDate desde, LocalDate hasta, String texto) {
    this.idDonanteHumano = idDonanteHumano;
    this.idDonanteJuridico = idDonanteJuridico;
    this.estadoDonacion = estadoDonacion;
    this.idCategoria = idCategoria;
    this.idSubcategoria = idSubcategoria;
    this.idNecesidad = idNecesidad;
    this.idEntidad = idEntidad;
    this.desde = desde;
    this.hasta = hasta;
    this.texto = texto;
  }
}
