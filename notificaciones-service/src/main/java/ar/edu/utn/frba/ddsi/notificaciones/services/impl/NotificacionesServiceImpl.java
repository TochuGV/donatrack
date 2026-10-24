package ar.edu.utn.frba.ddsi.notificaciones.services.impl;

import ar.edu.utn.frba.ddsi.notificaciones.dto.DestinatarioIdDTO;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionResponse;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionUpdateRequest;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.notificaciones.mappers.NotificacionMapper;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.EstadoNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.NotificacionRepository;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class NotificacionesServiceImpl implements NotificacionService {
  private final NotificacionRepository repository;
  private final NotificacionMapper mapper;

  @Override
  public List<NotificacionResponse> getAll(DestinatarioIdDTO destinatarioId) {
    return this.repository.findAll().stream()
      .filter(n -> destinatarioId.id() == null || destinatarioId.tipoDestinatario() == null ||
        n.getDestinatario().getId()
          .getTipoDestinatario().toString()
          .equalsIgnoreCase(destinatarioId.tipoDestinatario()) &&
        Objects.equals(n.getDestinatario().getId().getId(), destinatarioId.id())
      )
      .map(this.mapper::toResponse).toList();
  }

  @Override
  public NotificacionResponse getById(Long id) {
    return this.mapper.toResponse(this.buscarPorId(id));  }

  @Override
  public NotificacionResponse update(Long id, NotificacionUpdateRequest request) {
    Notificacion notificacion = this.buscarPorId(id);

    if (EstadoNotificacion.LEIDA.name().equals(request.nuevoEstado())) {
      notificacion.marcarComoLeida();
    }

    return this.mapper.toResponse(this.repository.save(notificacion));
  }

  @Override
  public void delete(Long id) {
    Notificacion notificacionABorrar = this.buscarPorId(id);
    this.repository.delete(notificacionABorrar);
  }

  private Notificacion buscarPorId(Long id) {
    return this.repository.findById(id)
      .orElseThrow(() -> new ResourceNotFoundException("No se encontró a ningun camion con el ID: " + id));
  }
}
