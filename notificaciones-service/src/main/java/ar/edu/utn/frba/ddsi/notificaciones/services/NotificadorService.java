package ar.edu.utn.frba.ddsi.notificaciones.services;

public interface NotificadorService {
  void enviarNotificacion(String destino, String mensaje, String tipoMedio);
}
