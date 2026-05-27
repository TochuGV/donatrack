package ar.edu.utn.frba.ddsi.notificaciones.models.repositories;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;

public interface NotificacionRepository {
  Notificacion save(Notificacion notificacion);
}
