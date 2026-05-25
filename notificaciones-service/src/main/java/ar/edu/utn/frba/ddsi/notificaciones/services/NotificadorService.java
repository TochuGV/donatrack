package ar.edu.utn.frba.ddsi.notificaciones.services;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;

public interface NotificadorService {
  Notificacion crearYEnviarNotificacion(Destinatario destinatario, String mensaje);
}
