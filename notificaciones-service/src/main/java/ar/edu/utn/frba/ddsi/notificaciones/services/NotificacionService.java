package ar.edu.utn.frba.ddsi.notificaciones.services;

import ar.edu.utn.frba.ddsi.notificaciones.dto.DestinatarioIdDTO;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionResponse;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionUpdateRequest;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.EstadoNotificacion;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NotificacionService {
  Page<NotificacionResponse> getAll(DestinatarioIdDTO destinatarioId, EstadoNotificacion estado, Pageable pageable);
  NotificacionResponse getById(Long id);
  NotificacionResponse update(Long id, NotificacionUpdateRequest request);
  void delete(Long id);
}
