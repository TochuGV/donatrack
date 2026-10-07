package ar.edu.utn.frba.ddsi.incentivos.clients;

import ar.edu.utn.frba.ddsi.incentivos.config.RestN8nProperties;
import ar.edu.utn.frba.ddsi.incentivos.dto.donante.DonantePublicacionDTO;
import ar.edu.utn.frba.ddsi.incentivos.exceptions.BadGateWayException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@Component
@Slf4j
public class N8nRestClient {
  private final RestTemplate restTemplate;
  private final RestN8nProperties propiedades;

  public N8nRestClient(RestTemplate restTemplate, RestN8nProperties propiedades) {
    this.restTemplate = restTemplate;
    this.propiedades = propiedades;
  }

  private void publicarDonante(DonantePublicacionDTO dto) {
    URI uri = UriComponentsBuilder.fromUriString(propiedades.getBaseUrl())
        .build()
        .toUri();

    restTemplate.postForObject(uri, dto, Void.class);
  }

  @Async("n8nExecutor")
  public void publicarAsync(DonantePublicacionDTO dto) {
    log.info("[n8n] - Publicado en n8n: {}", dto.usuario());
    try {
      this.publicarDonante(dto);
    } catch (Exception e) {
      throw new BadGateWayException("[n8n] - Error publicando en n8n : " + e.getMessage());
      //log.error("[n8n] - Fallo");
    }
  }
}