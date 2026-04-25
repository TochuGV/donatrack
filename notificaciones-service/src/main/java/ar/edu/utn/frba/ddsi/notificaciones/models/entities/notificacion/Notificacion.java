package ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion;

public class Notificacion {
  private Long id;
  private String destino;
  private String mensaje;
  private EstadoNotificacion estado;

  public Notificacion(String destino, String mensaje) {
    this.destino = destino;
    this.mensaje = mensaje;
    this.estado = EstadoNotificacion.PENDIENTE;
  }

  public void marcarComoCompletada() { this.estado = EstadoNotificacion.COMPLETADA; }
  public void marcarComoFallida() { this.estado = EstadoNotificacion.FALLIDA; }
}