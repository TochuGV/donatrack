package ar.edu.utn.frba.ddsi.notificaciones.services.impl;

import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionResponse;
import ar.edu.utn.frba.ddsi.notificaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.notificaciones.mappers.NotificacionMapper;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.Notificacion;
import ar.edu.utn.frba.ddsi.notificaciones.models.repositories.NotificacionRepository;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificacionesServiceImpl implements NotificacionService {
  private final NotificacionRepository repository;
  private final NotificacionMapper mapper;

  @Override
  public List<NotificacionResponse> getAll() {
    return this.repository.findAll().stream().map(this.mapper::toResponse).toList();
  }

  @Override
  public NotificacionResponse getById(Long id) {
    return this.mapper.toResponse(this.buscarPorId(id));  }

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
