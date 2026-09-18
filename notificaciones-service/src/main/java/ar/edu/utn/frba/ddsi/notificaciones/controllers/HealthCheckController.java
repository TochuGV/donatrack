package ar.edu.utn.frba.ddsi.notificaciones.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthCheckController {

  @GetMapping("/health")
  public String checkHealth() {
    return "Hola desde el servicio de Notificaciones.";
  }
}
