package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.common.dto.pageable.PageResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI.RoutingResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.ruta.CambioEstadoRutaRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.ruta.RequestIdRutaResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.ruta.MetricasRutasResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.ruta.RutaResponse;
import ar.edu.utn.frba.ddsi.logistica.services.RequestIdRutaService;
import ar.edu.utn.frba.ddsi.logistica.services.RutaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;

@RestController
@RequestMapping("/rutas")
@RequiredArgsConstructor
public class RutaController {
  private final ObjectMapper objectMapper;
  private final RutaService rutaService;
  private final RequestIdRutaService requestIdRutaService;

  @Value("${rest-routing.callback-secret}")
  private String clientSecret;

  private static final Logger log = LoggerFactory.getLogger(RutaController.class);

  @PostMapping("/callback")
  public ResponseEntity<String> recibirRutasCalculadas(
      @RequestHeader(value = "X-Signature", required = false) String signatureRecibida,
      @RequestBody String rawBody) {

    if (!esSignatureValida(signatureRecibida, rawBody)) {
      log.error("Intento de acceso denegado al Webhook. Firma inválida.");
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("No autorizado");
    }

    log.info("Webhook recibido: La API terminó de calcular las rutas.");

    try {
      RoutingResponse payload = objectMapper.readValue(rawBody, RoutingResponse.class);
      rutaService.procesarRutasGeneradas(payload);
    } catch (Exception e) {
      log.error("Error interno procesando las rutas: {}", e.getMessage());
    }

    return ResponseEntity.ok("Rutas recibidas y procesadas con éxito.");
  }

  @GetMapping
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('VER_RUTAS')")
  public PageResponse<RutaResponse> getAll(
      @PageableDefault(size = 9) Pageable pageable
  ) {
    return PageResponse.from(this.rutaService.getAll(pageable));
  }

  @GetMapping("/metricas")
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('VER_RUTAS')")
  public MetricasRutasResponse getMetricas() {
    return this.rutaService.obtenerMetricas();
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('VER_RUTAS')")
  public RutaResponse getById(@PathVariable String id) {
    return this.rutaService.getById(id);
  }

  @GetMapping(params = "camionId")
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('VER_RUTAS')")
  public RutaResponse getByCamionId(@RequestParam String camionId) {
    return this.rutaService.getByCamionId(camionId);
  }

  @PatchMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('GESTIONAR_LOGISTICA')")
  public RutaResponse update(@PathVariable String id, @Valid @RequestBody CambioEstadoRutaRequest request) {
    return this.rutaService.cambiarEstadoRuta(id, request);
  }

  @GetMapping("/requests")
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('VER_RUTAS')")
  public List<RequestIdRutaResponse> getAllRequests(
      //@PageableDefault(size = 9) Pageable pageable
  ) {
    return this.requestIdRutaService.getAll();
  }

  @GetMapping(path = "/requests", params = "pendiente=true")
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('VER_RUTAS')")
  public PageResponse<RequestIdRutaResponse> getAllRequestsPendientes(
      @PageableDefault(size = 9) Pageable pageable
  ) {
    return PageResponse.from(this.requestIdRutaService.getAllPendientes(pageable));
  }

  @PostMapping("/requests")
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('GESTIONAR_LOGISTICA')")
  public List<RequestIdRutaResponse> pollingManualAll(){
    return this.rutaService.realizarPolling();
  }

  @PostMapping("/requests/{requestId}")
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('GESTIONAR_LOGISTICA')")
  public RequestIdRutaResponse pollingManualById(@PathVariable String requestId){
    return this.rutaService.realizarPollingById(requestId);
  }

  private boolean esSignatureValida(String signatureRecibida, String rawBody) {
    if (signatureRecibida == null || !signatureRecibida.startsWith("sha256=")) return false;

    try {
      Mac mac = Mac.getInstance("HmacSHA256");
      mac.init(new SecretKeySpec(clientSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
      byte[] hashEsperado = mac.doFinal(rawBody.getBytes(StandardCharsets.UTF_8));

      String hexEsperado = "sha256=" + HexFormat.of().formatHex(hashEsperado);
      byte[] esperadoBytes = hexEsperado.getBytes(StandardCharsets.UTF_8);
      byte[] recibidoBytes = signatureRecibida.getBytes(StandardCharsets.UTF_8);

      // Comparación en tiempo constante para evitar timing attacks
      return MessageDigest.isEqual(esperadoBytes, recibidoBytes);
    } catch (Exception e) {
      log.error("Error al verificar la firma: {}", e.getMessage());
      return false;
    }
  }


}