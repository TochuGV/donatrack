package ar.edu.utn.frba.ddsi.notificaciones.services.impl;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.Destinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificador;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.NotificacionRepository;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificadorService;
import org.springframework.stereotype.Service;

@Service
public class NotificadorServiceImpl implements NotificadorService {
  private final Notificador notificador;
  private final NotificacionRepository repository;

  public NotificadorServiceImpl(Notificador notificador, NotificacionRepository repository) {
    this.notificador = notificador;
    this.repository = repository;
  }

  @Override
  public Notificacion crearYEnviarNotificacion(Destinatario destinatario, String mensaje){ // TODO: cambiar el return a un DTO, o void quiza
    Notificacion notificacion = notificador.enviarNotificacion(destinatario, mensaje);
    return repository.save(notificacion);
  }
}
