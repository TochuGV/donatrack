package ar.edu.utn.frba.ddsi.donaciones.utils.filtros;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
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
}
