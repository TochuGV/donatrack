package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.config.RestRutasProperties;
import ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI.ConfigPatchDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI.ConfigPostDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.ruta.RegistroGrupoResponse;
import ar.edu.utn.frba.ddsi.logistica.exceptions.BadGateWayException;
import ar.edu.utn.frba.ddsi.logistica.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.logistica.services.CallbackService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@Service
@Slf4j
@RequiredArgsConstructor
public class CallbackServiceImpl implements CallbackService {
  private final RestTemplate restTemplate;
  private final RestRutasProperties properties;

  @Override
  public RegistroGrupoResponse registrarNombreGrupo() {
    log.info("Iniciando registro de Webhook en la API de Rutas...");

    URI uri = UriComponentsBuilder
        .fromUriString(properties.getBaseUrl())
        .path("/groups")
        .build()
        .toUri();

    ConfigPostDTO body = new ConfigPostDTO(properties.getGroupName(), properties.getCallbackUrl());
    HttpEntity<ConfigPostDTO> requestEntity = new HttpEntity<>(body);

    try {
      log.info("Webhook registrado nativamente con API Key.");
      return restTemplate.postForObject(uri, requestEntity, RegistroGrupoResponse.class);
    } catch (Exception e) {
      throw new BadGateWayException("Error al registrar el Webhook: " + e.getMessage());
    }
  }

  @Override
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
      log.error("La API externa de Rutas está caída. Iniciando Logística sin actualizar el webhook: {}", e.getMessage());
      //throw new BadGateWayException("Error al actualizar el Webhook: " + e.getMessage());
    }
  }
}
