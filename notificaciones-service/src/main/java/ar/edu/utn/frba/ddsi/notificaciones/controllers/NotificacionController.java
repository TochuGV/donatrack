package ar.edu.utn.frba.ddsi.notificaciones.controllers;

import ar.edu.utn.frba.ddsi.common.dto.pageable.PageResponse;
import ar.edu.utn.frba.ddsi.notificaciones.dto.DestinatarioIdDTO;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionResponse;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionUpdateRequest;
import ar.edu.utn.frba.ddsi.notificaciones.models.entities.notificacion.EstadoNotificacion;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/notificaciones")
public class NotificacionController {
  private final NotificacionService service;

  @GetMapping
  public PageResponse<NotificacionResponse> getAll(
      @Valid DestinatarioIdDTO destinatarioId,
      @RequestParam(required = false) EstadoNotificacion estado,
      @PageableDefault(size = 9) Pageable pageable) {
    return PageResponse.from(this.service.getAll(destinatarioId, estado,pageable));
  }

  @GetMapping("/{id}")
  public NotificacionResponse getById(@PathVariable Long id) {
    return this.service.getById(id);
  }

  @PatchMapping("/{id}")
  public NotificacionResponse update(@PathVariable Long id, @Valid @RequestBody NotificacionUpdateRequest request) {
    return this.service.update(id, request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    this.service.delete(id);
  }
}
