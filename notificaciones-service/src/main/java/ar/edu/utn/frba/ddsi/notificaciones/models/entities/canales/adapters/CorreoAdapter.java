package ar.edu.utn.frba.ddsi.notificaciones.models.entities.canales.adapters;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.canales.ResultadoEnvio;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;

public interface CorreoAdapter {
  ResultadoEnvio enviarCorreo(Notificacion notificacion);
}
