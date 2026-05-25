package ar.edu.utn.frba.ddsi.notificaciones.services;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.Destinatario;

public interface NotificadorService {
  void crearYEnviarNotificacion(Destinatario destinatario, String mensaje);
}
