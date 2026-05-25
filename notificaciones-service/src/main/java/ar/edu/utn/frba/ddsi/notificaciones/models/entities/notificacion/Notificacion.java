package ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.Destinatario;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
public class Notificacion {
  @Setter
  private Long id;
  private Destinatario destinatario;
  private String mensaje;
  private LocalDate fechaCreacion;

  @Getter(AccessLevel.NONE) // Para que no aplique el Getter de lombok y se use un metodo mas seguro
  private List<RegistroEstadoNotificacion> historialEstadosNotificacion = new ArrayList<>();

  public Notificacion(Destinatario destinatario, String mensaje) {
    this.destinatario = destinatario;
    this.mensaje = mensaje;
    this.fechaCreacion = LocalDate.now();
    this.historialEstadosNotificacion.add(new RegistroEstadoNotificacion(EstadoNotificacion.PENDIENTE));
  }

  public void marcarComoCompletada() {
    cerrarEstadoAnterior();
    this.historialEstadosNotificacion.add(new RegistroEstadoNotificacion(EstadoNotificacion.COMPLETADA));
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

  public List<RegistroEstadoNotificacion> getHistorialEstadosNotificacion() {
    return Collections.unmodifiableList(this.historialEstadosNotificacion);
  }
}