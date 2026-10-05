package ar.edu.utn.frba.ddsi.notificaciones.services;

import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionResponse;
import java.util.List;

public interface NotificacionService {
  List<NotificacionResponse> getAll();
  NotificacionResponse getById(Long id);
  void delete(Long id);
}
