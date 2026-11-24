package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.common.exceptions.BadGatewayException;
import ar.edu.utn.frba.ddsi.logistica.config.RestRutasProperties;
import ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI.ConfigPatchDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI.ConfigPostDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.ruta.RegistroGrupoResponse;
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
    log.info("Registrando webhook en API de rutas | grupo={}", properties.getGroupName());

    URI uri = UriComponentsBuilder
        .fromUriString(properties.getBaseUrl())
        .path("/groups")
        .build()
        .toUri();

    ConfigPostDTO body = new ConfigPostDTO(properties.getGroupName(), properties.getCallbackUrl());
    HttpEntity<ConfigPostDTO> requestEntity = new HttpEntity<>(body);

    try {
      RegistroGrupoResponse response = restTemplate.postForObject(uri, requestEntity, RegistroGrupoResponse.class);
      log.info("Webhook registrado en API de rutas | grupo={}", properties.getGroupName());
      return response;
    } catch (Exception e) {
      log.error("Error registrando webhook en API de rutas | grupo={} mensaje={}",
          properties.getGroupName(), e.getMessage(), e);
      throw new BadGatewayException("Error al registrar el Webhook: " + e.getMessage());
    }
  }

  @Override
  @PostConstruct
  public void actualizarWebhookAlArrancar() {
    if (!properties.isCallbackEnabled()) {
      log.info("Actualización automática de webhook omitida | motivo=callback_deshabilitado");
      return;
    }

    log.info("Actualizando webhook en API de rutas al arrancar");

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
      log.info("Webhook actualizado en API de rutas");
    } catch (Exception e) {
      log.error("API externa de rutas no disponible al arrancar (se continúa sin actualizar webhook) | mensaje={}",
          e.getMessage(), e);
      //throw new BadGateWayException("Error al actualizar el Webhook: " + e.getMessage());
    }
  }
}
