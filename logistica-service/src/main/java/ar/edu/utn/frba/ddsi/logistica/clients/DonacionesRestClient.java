package ar.edu.utn.frba.ddsi.logistica.clients;

import ar.edu.utn.frba.ddsi.logistica.config.RestDonacionesProperties;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.DonacionEntregaDTO;
import java.net.URI;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class DonacionesRestClient {
  private final RestTemplate restTemplate;
  private final RestDonacionesProperties propiedades;

  public DonacionesRestClient(RestTemplate restTemplate, RestDonacionesProperties propiedades) {
    this.restTemplate = restTemplate;
    this.propiedades = propiedades;
  }

  public List<DonacionEntregaDTO> buscarEntregasDelDia() {
    URI uri = UriComponentsBuilder.fromUriString(propiedades.getBaseUrl())
        .path("/entregas")
        .build()
        .toUri();

    try {
      // Pedimos un Array en lugar de una Lista
      DonacionEntregaDTO[] arrayRespuesta = restTemplate.getForObject(uri, DonacionEntregaDTO[].class);

      if (arrayRespuesta != null) {
        return List.of(arrayRespuesta); // En Java 11+ List.of o Arrays.asList
      }
    } catch (Exception e) {
      System.err.println("Error al obtener las entregas: " + e.getMessage());
    }

    return Collections.emptyList();
  }

}