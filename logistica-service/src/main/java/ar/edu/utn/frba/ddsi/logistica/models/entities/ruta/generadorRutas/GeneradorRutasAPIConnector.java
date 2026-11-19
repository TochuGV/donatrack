package ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.generadorRutas;

import ar.edu.utn.frba.ddsi.logistica.exceptions.BadGateWayException;
import java.time.LocalDateTime;
import java.util.UUID;

import ar.edu.utn.frba.ddsi.logistica.config.RestRutasProperties;
import ar.edu.utn.frba.ddsi.logistica.config.WareHouseConfig;
import ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI.*;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import java.net.URI;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class GeneradorRutasAPIConnector {
  private final RestTemplate restTemplate;
  private final RestRutasProperties properties;
  private final WareHouseConfig wareHouseConfig;

  public String generarRutas(List<EntregaDTO> entregas, List<Camion> camiones) {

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

    String requestId = UUID.randomUUID().toString();
    RoutingRequest request = new RoutingRequest(
        requestId,
        new TimeWindowDTO(
            LocalDateTime.parse("2026-09-21T09:00:00"),
            LocalDateTime.parse("2026-09-21T18:00:00")
        ),
        new WarehouseDTO(wareHouseConfig.getLatitud(), wareHouseConfig.getLongitud(), wareHouseConfig.getCalle()),
        deliveryDTOs,
        truckDTOs
    );

    HttpHeaders headers = new HttpHeaders();
    headers.set("Authorization", properties.getKey());
    HttpEntity<RoutingRequest> requestEntity = new HttpEntity<>(request, headers);

    try {
      restTemplate.postForObject(uri, requestEntity, String.class);
      log.info("Solicitud de cálculo de rutas enviada | requestId={} entregas={} camiones={}",
          requestId, entregas.size(), camiones.size());
      return requestId;
    } catch (Exception e) {
      log.error("Error solicitando cálculo de rutas a API externa | requestId={} mensaje={}",
          requestId, e.getMessage(), e);
      throw new BadGateWayException("Error al solicitar cálculo de rutas:" + e.getMessage());
    }
  }

  public PollingResponse consultarEstadoPlanificacion(String requestId) {
    URI uri = UriComponentsBuilder
        .fromUriString(properties.getBaseUrl())
        .path("/plan-route/{id}")
        .buildAndExpand(requestId)
        .toUri();

    HttpHeaders headers = new HttpHeaders();
    headers.set("Authorization", properties.getKey());
    HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

    try {
      ResponseEntity<PollingResponse> response = restTemplate.exchange(
          uri, HttpMethod.GET, requestEntity, PollingResponse.class
      );
      return response.getBody();
    } catch (Exception e) {
      throw new BadGateWayException("Error al consultar el estado de planificacion para request " + requestId + " : " + e.getMessage());
    }
  }
}
