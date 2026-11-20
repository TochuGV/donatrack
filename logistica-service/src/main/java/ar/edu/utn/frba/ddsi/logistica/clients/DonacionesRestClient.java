package ar.edu.utn.frba.ddsi.logistica.clients;

import ar.edu.utn.frba.ddsi.common.utils.SystemJwtGenerator;
import ar.edu.utn.frba.ddsi.logistica.config.RestDonacionesProperties;
import ar.edu.utn.frba.ddsi.logistica.dto.donacion.CambioEstadoDonacionesRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.donacion.CambioEstadoDonacionRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.DonacionEntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.exceptions.BadGateWayException;
import java.net.URI;
import java.util.Collections;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Component
@Slf4j
public class DonacionesRestClient {
  private final RestTemplate restTemplate;
  private final RestDonacionesProperties propiedades;

  @Value("${jwt.secret}")
  private String secret;

  public DonacionesRestClient(
      @Qualifier("loadBalancedRestTemplate") RestTemplate restTemplate,
      RestDonacionesProperties propiedades) {
    this.restTemplate = restTemplate;
    this.propiedades = propiedades;
  }

  public List<DonacionEntregaDTO> buscarEntregasDelDia() {
    URI uri = UriComponentsBuilder.fromUriString(propiedades.getBaseUrl())
        .path("/entregas")
        .build()
        .toUri();

    String token = SystemJwtGenerator.generarToken(
        "sistema-logistica",
        List.of("SERV_VER_ENTREGAS"),
        secret
    );
    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(token);
    HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

    try {
      ResponseEntity<DonacionEntregaDTO[]> response = restTemplate.exchange(
          uri,
          HttpMethod.GET,
          requestEntity,
          DonacionEntregaDTO[].class
      );
      if (response.getBody() != null) return List.of(response.getBody());
    } catch (Exception e) {
      throw new BadGateWayException("Error al obtener las entregas del dia: " + e.getMessage());
    }
    return Collections.emptyList();
  }

  public void cambiarEstadoDonaciones(List<Long> ids, String nuevoEstado, String motivo) {
    URI uri = UriComponentsBuilder.fromUriString(propiedades.getBaseUrl())
        .path("/donaciones")
        .buildAndExpand(ids)
        .toUri();

    String token = SystemJwtGenerator.generarToken(
        "sistema-logistica",
        List.of("SERV_EDITAR_DONACIONES"),
        secret
    );
    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(token);
    CambioEstadoDonacionesRequest requestBody = new CambioEstadoDonacionesRequest(ids, nuevoEstado, motivo);
    try {
      HttpEntity<CambioEstadoDonacionesRequest> requestEntity = new HttpEntity<>(requestBody, headers);
      restTemplate.patchForObject(uri, requestEntity, Void.class);
      log.info("Estado de donaciones actualizado en donaciones-service | cantidad={} nuevoEstado={}",
          ids != null ? ids.size() : 0, nuevoEstado);
    } catch (Exception e) {
      log.error("Error actualizando estado de donaciones en donaciones-service | cantidad={} nuevoEstado={} mensaje={}",
          ids != null ? ids.size() : 0, nuevoEstado, e.getMessage(), e);
      throw new BadGateWayException("Error al actualizar estado de donación"+ ids + " : " + e.getMessage());
    }
  }


}