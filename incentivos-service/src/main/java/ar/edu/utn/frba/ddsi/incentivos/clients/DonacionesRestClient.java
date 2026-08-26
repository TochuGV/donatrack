package ar.edu.utn.frba.ddsi.incentivos.clients;

import ar.edu.utn.frba.ddsi.incentivos.config.RestDonacionesProperties;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.DonacionDTO;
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

  public List<DonacionDTO> buscarPorIds(List<Long> ids) {
    URI uri = UriComponentsBuilder.fromUriString(propiedades.getBaseUrl())
        .path("/donaciones")
        .queryParam("ids", ids)
        .build()
        .toUri();

    DonacionDTO[] response = restTemplate.getForObject(uri, DonacionDTO[].class);
    return response != null ? List.of(response) : List.of();
  }
}