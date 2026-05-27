package ar.edu.utn.frba.ddsi.notificaciones.models.entities.canalNotificacion;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;

public interface CanalNotificacion {
  String contactar(Notificacion notificacion);
}
