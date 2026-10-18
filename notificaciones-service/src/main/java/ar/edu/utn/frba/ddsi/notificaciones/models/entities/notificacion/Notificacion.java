package ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.Destinatario;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Entity
@Table(name="Notificacion")
public class Notificacion {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumns({
          @JoinColumn(name = "tipoDestinatario", referencedColumnName = "tipoDestinatario"),
          @JoinColumn(name = "destinatarioId", referencedColumnName = "id")
  })
  private Destinatario destinatario;

  @Column(name="mensaje", columnDefinition = "TEXT", nullable = false)
  private String mensaje;

  @Column(name="fechaCreacion", nullable = false)
  private LocalDate fechaCreacion;

  @Getter(AccessLevel.NONE)
  @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
  @JoinColumn(name="notificacionId", referencedColumnName = "id")
  private final List<RegistroEstadoNotificacion> historialEstadosNotificacion = new ArrayList<>();

  public Notificacion(Destinatario destinatario, String mensaje) {
    this.destinatario = destinatario;
    this.mensaje = mensaje;
    this.fechaCreacion = LocalDate.now();
    this.historialEstadosNotificacion.add(new RegistroEstadoNotificacion(EstadoNotificacion.PENDIENTE));
  }

  public void marcarComoLeida() {
    cerrarEstadoAnterior();
    this.historialEstadosNotificacion.add(new RegistroEstadoNotificacion(EstadoNotificacion.LEIDA));
  }

  public void marcarComoEnviada() {
    cerrarEstadoAnterior();
    this.historialEstadosNotificacion.add(new RegistroEstadoNotificacion(EstadoNotificacion.ENVIADA));
  }

  public void marcarComoFallida(String motivo) {
    cerrarEstadoAnterior();
    this.historialEstadosNotificacion.add(new RegistroEstadoNotificacion(EstadoNotificacion.FALLIDA, motivo));
  }

  private void cerrarEstadoAnterior() {
    if (!this.historialEstadosNotificacion.isEmpty()) {
      RegistroEstadoNotificacion ultimoEstado = this.historialEstadosNotificacion.getLast();
      ultimoEstado.finalizarEstado();
    }
  }

  public List<RegistroEstadoNotificacion> obtenerHistorialEstadosNotificacion() {
    return Collections.unmodifiableList(this.historialEstadosNotificacion);
  }
}