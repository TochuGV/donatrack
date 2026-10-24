package ar.edu.utn.frba.ddsi.notificaciones.services;

import ar.edu.utn.frba.ddsi.notificaciones.dto.DestinatarioIdDTO;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionResponse;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionUpdateRequest;
import java.util.List;

public interface NotificacionService {
  List<NotificacionResponse> getAll(DestinatarioIdDTO destinatarioId);
  NotificacionResponse getById(Long id);
  NotificacionResponse update(Long id, NotificacionUpdateRequest request);
  void delete(Long id);
}
