package ar.edu.utn.frba.ddsi.notificaciones.services.impl;

import ar.edu.utn.frba.ddsi.common.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.notificaciones.dto.DestinatarioIdDTO;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionResponse;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionUpdateRequest;
import ar.edu.utn.frba.ddsi.notificaciones.mappers.NotificacionMapper;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto.TipoDestinatario;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.EstadoNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.NotificacionRepository;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class NotificacionServiceImpl implements NotificacionService {
  private final NotificacionRepository repository;
  private final NotificacionMapper mapper;

  @Override
  public Page<NotificacionResponse> getAll(DestinatarioIdDTO destinatarioId, EstadoNotificacion estado, Pageable pageable) {

    // Definimos los estados que el front tiene permitido ver
    List<EstadoNotificacion> estadosVisibles;

    if (estado == null) {
      // Si no filtra, muestra los estados a mostrar en front (ENVIADA Y LEIDA) y sino, filtras
      estadosVisibles = List.of(EstadoNotificacion.ENVIADA, EstadoNotificacion.LEIDA);
    } else if (estado == EstadoNotificacion.ENVIADA || estado == EstadoNotificacion.LEIDA) {
      estadosVisibles = List.of(estado);
    } else {
      throw new IllegalArgumentException("El estado especificado no está permitido para visualización.");
    }

    // Se ejecuta la consulta
    Page<Notificacion> paginaNotificaciones = this.repository.findByDestinatario(
        TipoDestinatario.valueOf(destinatarioId.tipoDestinatario()),
        destinatarioId.id(),
        estadosVisibles,
        pageable
    );

    return paginaNotificaciones.map(this.mapper::toResponse);
  }

  @Override
  public NotificacionResponse getById(Long id) {
    return this.mapper.toResponse(this.buscarPorId(id));
  }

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
    this.repository.delete(this.buscarPorId(id));
  }

  private Notificacion buscarPorId(Long id) {
    return this.repository.findById(id)
      .orElseThrow(() -> new ResourceNotFoundException("No se encontró ninguna notificación con el ID: " + id));
  }
}
