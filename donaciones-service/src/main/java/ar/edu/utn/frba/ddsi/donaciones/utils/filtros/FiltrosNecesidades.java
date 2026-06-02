package ar.edu.utn.frba.ddsi.donaciones.utils.filtros;

import java.time.LocalDate;
import java.util.Map;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
public class FiltrosNecesidades {
  private Boolean estaSatisfecha;
  private Map<Long, Integer> cantidadesRecibidas;
  private Boolean esRecurrente;
  private Boolean estaVencida;
  private LocalDate fechaFinalizacion;
  private Long entidadId;

  public FiltrosNecesidades(Boolean estaSatisfecha, Map<Long, Integer> cantidadesRecibidas, Boolean esRecurrente, Boolean estaVencida, LocalDate fechaFinalizacion, Long entidadId) {
    this.estaSatisfecha = estaSatisfecha;
    this.esRecurrente = esRecurrente;
    this.estaVencida = estaVencida;
    this.fechaFinalizacion = fechaFinalizacion;
    this.cantidadesRecibidas = cantidadesRecibidas;
    this.entidadId = entidadId;
  }
}
