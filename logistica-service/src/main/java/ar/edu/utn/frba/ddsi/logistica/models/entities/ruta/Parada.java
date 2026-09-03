package ar.edu.utn.frba.ddsi.logistica.models.entities.ruta;

import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Reference;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Getter
@Setter
@Entity
public class Parada {
  private Integer numero;
  private LocalDateTime horaDeLlegada;
  @Reference(idOnly = true)
  private Entrega entregaAsociada; // TODO: No queda mejor 'entrega' solo?
}
