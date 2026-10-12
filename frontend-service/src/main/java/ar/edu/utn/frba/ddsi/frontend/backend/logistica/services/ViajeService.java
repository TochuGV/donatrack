package ar.edu.utn.frba.ddsi.frontend.backend.logistica.services;

import ar.edu.utn.frba.ddsi.common.dto.error.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.donacion.DonacionDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.viaje.ViajeResponse;
import ar.edu.utn.frba.ddsi.frontend.common.WebApiCallerService;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

@Service
@RequiredArgsConstructor
public class ViajeService {
  private final WebApiCallerService webApiCallerService;

  @Value("${logistica.service.url}/viajes")
  private String backendUrl;

  public PageResponse<ViajeResponse> findAll(Boolean activo, Long entidadId, Long humanoId, Long juridicaId, Integer page, Integer size) {
    UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(backendUrl);
    if (activo != null) builder.queryParam("activo", activo);
    if (entidadId != null) builder.queryParam("entidadId", entidadId);
    if (humanoId != null) builder.queryParam("humanoId", humanoId);
    if (juridicaId != null) builder.queryParam("juridicaId", juridicaId);

    String url = builder
        .queryParam("page", page)
        .queryParam("size", size)
        .toUriString();
    //List<ViajeResponse> viajes = webApiCallerService.getList(url, ViajeResponse.class);
    return webApiCallerService.getPage(
        url, new ParameterizedTypeReference<PageResponse<ViajeResponse>>() {});
  }

  public PageResponse<EntregaResponse> findAllEntregasEnViajeByEntidadId(Long entidadId, Integer page, Integer size) {
    String url = UriComponentsBuilder.fromUriString(backendUrl + "/entregas")
        .queryParam("entidadId", entidadId)
        .queryParam("page", page)
        .queryParam("size", size)
        .toUriString();
    return webApiCallerService.getPage(
        url, new ParameterizedTypeReference<PageResponse<EntregaResponse>>() {}
    );
  }

  public PageResponse<DonacionDTO> findAllDonacionesEnViajeByDonanteId(Long idDonanteHumano, Long idDonanteJuridico, Integer page, Integer size) {
    UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(backendUrl + "/entregas/donaciones")
        .queryParam("page", page)
        .queryParam("size", size);
    if (idDonanteHumano != null) builder.queryParam("humanoId", idDonanteHumano);
    if (idDonanteJuridico != null) builder.queryParam("juridicaId", idDonanteJuridico);
    String url = builder.toUriString();
    return webApiCallerService.getPage(
        url, new ParameterizedTypeReference<PageResponse<DonacionDTO>>() {}
    );
  }

  public List<ViajeResponse> getViajeByEntregasId(List<String> ids){
    String url =  UriComponentsBuilder.fromUriString(backendUrl)
        .queryParam("idsEntregas", ids)
        .toUriString();
    return webApiCallerService.getList(url, ViajeResponse.class);
  }

  public List<ViajeResponse> getViajeByDonacionesId(List<Long> ids){
    String url =  UriComponentsBuilder.fromUriString(backendUrl)
        .queryParam("idsDonaciones", ids)
        .toUriString();
    return webApiCallerService.getList(url, ViajeResponse.class);
  }

}

