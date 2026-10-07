package ar.edu.utn.frba.ddsi.notificaciones.controllers;

import ar.edu.utn.frba.ddsi.notificaciones.dto.NotificacionResponse;
import ar.edu.utn.frba.ddsi.notificaciones.services.NotificacionService;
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
  public List<NotificacionResponse> getAll() {
    return this.service.getAll();
  }

  @GetMapping("/{id}")
  public NotificacionResponse getById(@PathVariable Long id) {
    return this.service.getById(id);
  }


  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    this.service.delete(id);
  }
}
