package ar.edu.utn.frba.ddsi.incentivos.clients;

import ar.edu.utn.frba.ddsi.common.exceptions.BadGatewayException;
import ar.edu.utn.frba.ddsi.common.utils.SystemJwtGenerator;
import ar.edu.utn.frba.ddsi.incentivos.config.RestDonacionesProperties;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.DonacionResponse;
import java.util.Arrays;
import java.util.Collections;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@Component
public class DonacionesRestClient {
  private final RestTemplate restTemplate;
  private final RestDonacionesProperties propiedades;
  @Value("${jwt.secret}")
  private String secret;

  public DonacionesRestClient(
      @Qualifier("loadBalancedRestTemplate") RestTemplate restTemplate,
      RestDonacionesProperties propiedades
  ) {
    this.restTemplate = restTemplate;
    this.propiedades = propiedades;
  }

  public List<DonacionResponse> buscarPorIds(List<Long> ids) {
    URI uri = UriComponentsBuilder.fromUriString(propiedades.getBaseUrl())
        .path("/donaciones")
        .queryParam("ids", ids)
        .build()
        .toUri();
    String token = SystemJwtGenerator.generarToken(
        "sistema-incentivos",
        List.of("SERV_VER_DONACION"),
        secret
    );
    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(token);
    HttpEntity<Void> requestEntity = new HttpEntity<>(headers);
    try {
      ResponseEntity<DonacionResponse[]> response = restTemplate.exchange(
          uri,
          HttpMethod.GET,
          requestEntity,
          DonacionResponse[].class
      );
      if (response.getBody() != null) return Arrays.asList(response.getBody());
    } catch (Exception e) {
      throw new BadGatewayException("Error al donaciones nuevas: " + e.getMessage());
    }
    return Collections.emptyList();
  }
}