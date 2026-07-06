package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI.RoutingResponse;
import ar.edu.utn.frba.ddsi.logistica.services.RutaService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/logistica/rutas")
@RequiredArgsConstructor
public class CallbackController {
  private final RutaService rutaService;
  @Value("${rest-routing.callback-secret}")
  private String clientSecretConfigurado;
  private static final Logger log = LoggerFactory.getLogger(CallbackController.class);

  @PostMapping("/callback")
  public ResponseEntity<String> recibirRutasCalculadas(
      @RequestHeader(value = "Authorization", required = false) String secretRecibido,
      @RequestBody RoutingResponse payload) {

    if (secretRecibido == null || !secretRecibido.equals(clientSecretConfigurado)) {
      log.error("Intento de acceso denegado al Webhook. Secret incorrecto.");
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("No autorizado");
    }

    log.info("Webhook recibido: La API terminó de calcular las rutas.");

    try {
      rutaService.procesarRutasGeneradas(payload);
    } catch (Exception e) {
      log.error("Error interno procesando las rutas: {}", e.getMessage());
    }

    return ResponseEntity.ok("Rutas recibidas y procesadas con éxito.");
  }
}
