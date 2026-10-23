package ar.edu.utn.frba.ddsi.notificaciones.controllers;

import ar.edu.utn.frba.ddsi.notificaciones.dto.DestinatarioIdDTO;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionResponse;
import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionUpdateRequest;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/notificaciones")
public class NotificacionController {
  private final NotificacionService service;

  @GetMapping
  public List<NotificacionResponse> getAll(@Valid DestinatarioIdDTO destinatarioId) {
    return this.service.getAll(destinatarioId);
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
