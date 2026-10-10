package ar.edu.utn.frba.ddsi.frontend.backend.logistica.services;

import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.viaje.ViajeResponse;
import ar.edu.utn.frba.ddsi.frontend.common.WebApiCallerService;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

@Service
@RequiredArgsConstructor
public class ViajeService {
  private final WebApiCallerService webApiCallerService;

  @Value("${logistica.service.url}/viajes")
  private String backendUrl;

  public List<ViajeResponse> findAll(Boolean activo, Long entidadId, Long humanoId, Long juridicaId) {
    UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(backendUrl);
    if (activo != null) builder.queryParam("activo", activo);
    if (entidadId != null) builder.queryParam("entidadId", entidadId);
    if (humanoId != null) builder.queryParam("humanoId", humanoId);
    if (juridicaId != null) builder.queryParam("juridicaId", juridicaId);

    String url = builder.toUriString();
    List<ViajeResponse> viajes = webApiCallerService.getList(url, ViajeResponse.class);
    return viajes == null ? Collections.emptyList() : viajes;
  }
}

