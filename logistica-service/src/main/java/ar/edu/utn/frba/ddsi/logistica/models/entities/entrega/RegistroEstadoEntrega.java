package ar.edu.utn.frba.ddsi.logistica.models.entities.entrega;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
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

  public RegistroEstadoEntrega(EstadoEntrega estadoEntrega) {
    this.estadoEntrega = estadoEntrega;
    this.fechaInicio = LocalDateTime.now();
  }
}
