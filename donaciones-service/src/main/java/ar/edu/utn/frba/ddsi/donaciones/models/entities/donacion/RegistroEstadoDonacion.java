package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@NoArgsConstructor(access  = AccessLevel.PROTECTED)
@Getter
@Setter
@Entity
@Table(name = "RegistroEstadoDonacion", indexes = {
    @Index(name = "idx_registro_donacion_estado_activo", columnList = "donacionSegmentadaId, estadoDonacion, fechaDeFinalizacion"),
    @Index(name = "idx_registro_estado", columnList = "estadoDonacion, fechaDeFinalizacion, fechaDeRegistro")
})
public class RegistroEstadoDonacion {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  @Column(name = "estadoDonacion", columnDefinition = "VARCHAR(20)")
  private EstadoDonacion estadoDonacion;

  @Column(name = "fechaDeRegistro", columnDefinition = "DATE", nullable = false)
  private LocalDateTime fechaDeRegistro;

  @Column(name = "fechaDeFinalizacion", columnDefinition = "DATE")
  private LocalDateTime fechaDeFinalizacion;

  @Column(name = "motivo", columnDefinition = "TEXT", nullable = false)
  private String motivo;

  public RegistroEstadoDonacion (EstadoDonacion estadoDonacion, String motivo) {
    this.estadoDonacion = estadoDonacion;
    this.motivo = motivo;
    this.fechaDeRegistro = LocalDateTime.now();
  }
}