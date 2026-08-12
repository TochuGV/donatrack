package ar.edu.utn.frba.ddsi.logistica.models.entities.ruta;

import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@AllArgsConstructor
@Getter
@Setter
public class Parada {
  private Integer numero;
  private LocalDateTime horaDeLlegada;
  private Entrega entregaAsociada;
}
