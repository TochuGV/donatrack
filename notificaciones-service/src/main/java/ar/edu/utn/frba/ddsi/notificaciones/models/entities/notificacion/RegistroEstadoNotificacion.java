package ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion;

import lombok.Getter;
import java.time.LocalDateTime;

@Getter
public class RegistroEstadoNotificacion {
  private EstadoNotificacion estado;
  private LocalDateTime fechaInicio;
  private LocalDateTime fechaFin;
  private String motivo;

  public RegistroEstadoNotificacion(EstadoNotificacion estado) {
    this.estado = estado;
    this.fechaInicio = LocalDateTime.now();
  }

  public RegistroEstadoNotificacion(EstadoNotificacion estado, String motivo) {
    this.estado = estado;
    this.fechaInicio = LocalDateTime.now();
    this.motivo = motivo;
  }

  public void finalizarEstado() {
    this.fechaFin = LocalDateTime.now();
  }
}