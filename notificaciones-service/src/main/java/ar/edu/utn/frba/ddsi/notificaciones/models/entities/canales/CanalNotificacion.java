package ar.edu.utn.frba.ddsi.notificaciones.models.entities.canales;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;

public interface CanalNotificacion {
  ResultadoEnvio contactar(Notificacion notificacion);
  TipoMedioContacto obtenerTipoMedioContacto();
}
