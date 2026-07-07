package ar.edu.utn.frba.ddsi.logistica.models.entities.ruta;

import java.time.LocalDateTime;
import java.util.UUID;

import ar.edu.utn.frba.ddsi.logistica.config.RestRutasProperties;
import ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI.*;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import java.net.URI;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
@RequiredArgsConstructor
public class GeneradorRutasAPIConnector {
  private final RestTemplate restTemplate;
  private final RestRutasProperties properties;
  private static final Logger log = LoggerFactory.getLogger(GeneradorRutasAPIConnector.class);

  public void registrarWebhookAlArrancar() {
    log.info("Iniciando registro de Webhook en la API de Rutas...");

    URI uri = UriComponentsBuilder
        .fromUriString(properties.getBaseUrl())
        .path("/groups")
        .build()
        .toUri();

    ConfigPostDTO body = new ConfigPostDTO(properties.getGroupName(), properties.getCallbackUrl());
    HttpHeaders headers = new HttpHeaders();
    headers.set("Authorization", properties.getKey());
    HttpEntity<ConfigPostDTO> requestEntity = new HttpEntity<>(body, headers);

    try {
      restTemplate.patchForObject(uri, requestEntity, Void.class);
      log.info("Webhook registrado nativamente con API Key.");
    } catch (Exception e) {
      log.error("Error al registrar el Webhook: {}", e.getMessage());
    }
  }

  @PostConstruct
  public void actualizarWebhookAlArrancar() {
    log.info("Iniciando actualizacion de Webhook en la API de Rutas...");

    URI uri = UriComponentsBuilder
      .fromUriString(properties.getBaseUrl())
      .path("/groups/me")
      .build()
      .toUri();

    ConfigPatchDTO body = new ConfigPatchDTO(properties.getCallbackUrl());
    HttpHeaders headers = new HttpHeaders();
    headers.set("Authorization", properties.getKey());
    HttpEntity<ConfigPatchDTO> requestEntity = new HttpEntity<>(body, headers);

    try {
      restTemplate.patchForObject(uri, requestEntity, Void.class);
      log.info("Webhook actualizado nativamente con API Key.");
    } catch (Exception e) {
      log.error("Error al actualizar el Webhook: {}", e.getMessage());
    }
  }

  public void generarRutas(List<EntregaDTO> entregas, List<Camion> camiones) {

    URI uri = UriComponentsBuilder
        .fromUriString(properties.getBaseUrl())
        .path("/plan-route")
        .build()
        .toUri();

    List<DeliveryDTO> deliveryDTOs = entregas.stream()
        .map(e -> new DeliveryDTO(
            e.id(),
            e.ubicacion().latitud(),
            e.ubicacion().longitud(),
            e.direccion().calle() + " " + e.direccion().altura() + ", " + e.direccion().provincia(),
            e.peso(),
            e.volumen()
        )).toList();

    List<TruckDTO> truckDTOs = camiones.stream()
        .map(c -> new TruckDTO(
            c.getId().toString(),
            c.getCapacidadDeCarga().getValor(),
            c.getCapacidadEnVolumen().getValor()))
        .toList();

    RoutingRequest request = new RoutingRequest(
        UUID.randomUUID().toString(),
        new TimeWindowDTO(
            LocalDateTime.parse("2026-09-21T09:00:00"),
            LocalDateTime.parse("2026-09-21T18:00:00")
        ),
        new WarehouseDTO(-34.3556, -58.42015, "Av. Corrientes 1234, CABA"),
        deliveryDTOs,
        truckDTOs
    );

    HttpHeaders headers = new HttpHeaders();
    headers.set("Authorization", properties.getKey());
    HttpEntity<RoutingRequest> requestEntity = new HttpEntity<>(request, headers);

    try {
      restTemplate.postForObject(uri, requestEntity, String.class);
      log.info("Petición de cálculo enviada. Esperando callback en ngrok...");
    } catch (Exception e) {
      log.error("Error al solicitar cálculo de rutas: {}", e.getMessage());
    }
  }
}
