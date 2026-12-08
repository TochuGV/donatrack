package ar.edu.utn.frba.ddsi.logistica.models.entities.entrega;

import dev.morphia.annotations.Entity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Entity
public class RegistroEstadoEntrega {
  private EstadoEntrega estadoEntrega;
  private LocalDateTime fechaInicio;
  @Setter
  private LocalDateTime fechaFin;
  @Setter
  private String motivo;

  public RegistroEstadoEntrega(EstadoEntrega estadoEntrega, String motivo) {
    this.estadoEntrega = estadoEntrega;
    this.fechaInicio = LocalDateTime.now();
    this.motivo = motivo;
  }
}
