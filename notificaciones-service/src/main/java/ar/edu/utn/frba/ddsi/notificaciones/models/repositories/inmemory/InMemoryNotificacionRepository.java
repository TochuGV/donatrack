package ar.edu.utn.frba.ddsi.notificaciones.models.repositories.inmemory;

import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.NotificacionRepository;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryNotificacionRepository implements NotificacionRepository {
  private final List<Notificacion> notificaciones = new ArrayList<>();
  private final AtomicLong idGenerator = new AtomicLong(1);

  @Override
  public Notificacion save(Notificacion notificacion){
    if (notificacion.getId() == null) {
      notificacion.setId(idGenerator.getAndIncrement()); // TODO: Ver una forma más segura de asignar un ID.
      notificaciones.add(notificacion);
    }
    return notificacion;
  }
}
