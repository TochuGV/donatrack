package ar.edu.utn.frba.ddsi.notificaciones.services;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.Destinatario;

public interface NotificadorService {
  void notificar(Destinatario destinatario, String mensaje);
}
