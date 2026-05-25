package ar.edu.utn.frba.ddsi.notificaciones.services.impl;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificador;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificadorService;
import org.springframework.stereotype.Service;

@Service
public class NotificadorServiceImpl implements NotificadorService {
  private final Notificador notificador;

  public NotificadorServiceImpl(Notificador notificador) {
    this.notificador = notificador;
  }

  @Override
  public void crearYEnviarNotificacion(Destinatario destinatario, String mensaje){
    Notificacion notificacion = notificador.enviarNotificacion(destinatario, mensaje);
  }
}
