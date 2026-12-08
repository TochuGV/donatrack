package ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.EnumType;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Entity
@Table(name="RegistroEstadoNotificacion")
public class RegistroEstadoNotificacion {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  @Column(name="estadoNotificacion", columnDefinition = "VARCHAR(20)", nullable = false)
  private EstadoNotificacion estado;

  @Column(name="fechaInicio", nullable = false)
  private LocalDateTime fechaInicio;

  @Column(name="fechaFin", nullable = true)
  private LocalDateTime fechaFin;

  @Column(name="motivo", columnDefinition = "TEXT", nullable = true)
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
