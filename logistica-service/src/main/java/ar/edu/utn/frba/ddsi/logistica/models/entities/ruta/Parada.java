package ar.edu.utn.frba.ddsi.logistica.models.entities.ruta;

import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class Parada {
  private Integer numero;
  private LocalDateTime horaDeLlegada;
  private Long idEntregaAsociada; // TODO: Tiene que tener la entrega total, no solo el ID.
}
