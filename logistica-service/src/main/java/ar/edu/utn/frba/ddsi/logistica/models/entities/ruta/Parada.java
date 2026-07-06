package ar.edu.utn.frba.ddsi.logistica.models.entities.ruta;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class Parada {
  private Integer numero;
  private LocalDateTime horaDeLlegada;
  private Long idEntregaAsociada;
}
