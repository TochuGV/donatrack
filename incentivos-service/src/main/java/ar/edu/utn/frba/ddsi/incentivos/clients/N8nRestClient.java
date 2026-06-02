package ar.edu.utn.frba.ddsi.incentivos.clients;

import ar.edu.utn.frba.ddsi.incentivos.config.RestN8nProperties;
import ar.edu.utn.frba.ddsi.incentivos.dto.donante.DonantePublicacionDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@Component
public class N8nRestClient {
  private static final Logger logger = LoggerFactory.getLogger(N8nRestClient.class);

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
    try {
      this.publicarDonante(dto);
      logger.info("[n8n] - Publicado en n8n: {}", dto.usuario());
    } catch (Exception e) {
      logger.error("[n8n] - Error publicando en n8n para {}", dto.usuario(), e);
    }
  }
}