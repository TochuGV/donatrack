package ar.edu.utn.frba.ddsi.notificaciones.services;

import ar.edu.utn.frba.ddsi.notificaciones.events.dto.DestinatarioEvent;

public interface NotificadorService {
  void notificar(DestinatarioEvent destinatarioEvent, String mensaje);
  void notificarAdministradores(String mensaje);
}
