package ar.edu.utn.frba.ddsi.incentivos.clients;

import ar.edu.utn.frba.ddsi.incentivos.config.RestDonacionesProperties;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.incentivos.exceptions.BadGateWayException;
import java.util.Arrays;
import java.util.Collections;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@Component
public class DonacionesRestClient {
  private final RestTemplate restTemplate;
  private final RestDonacionesProperties propiedades;

  public DonacionesRestClient(RestTemplate restTemplate, RestDonacionesProperties propiedades) {
    this.restTemplate = restTemplate;
    this.propiedades = propiedades;
  }

  public List<DonacionResponse> buscarPorIds(List<Long> ids) {
    URI uri = UriComponentsBuilder.fromUriString(propiedades.getBaseUrl())
        .path("/donaciones")
        .queryParam("ids", ids)
        .build()
        .toUri();
    try {
      DonacionResponse[] response = restTemplate.getForObject(uri, DonacionResponse[].class);
      if(response != null) return Arrays.asList(response);
    }catch (Exception e){
      throw new BadGateWayException("Error al donaciones nuevas: " + e.getMessage());
    }
    return Collections.emptyList();
  }
}