package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services;

import ar.edu.utn.frba.ddsi.common.dto.pageable.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.DonacionUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.FiltrosDonacionDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.MetricasDonacionesDonanteResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.MetricasDonacionesResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.landing.MetricasLandingResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.WebApiCallerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DonacionService {
  private final WebApiCallerService webApiCallerService;
  @Value("${donaciones.service.url}/donaciones")
  private String backendUrl;

  public DonacionResponse findById(Long id) {
    return webApiCallerService.get(backendUrl + "/" + id, DonacionResponse.class);
  }

  public DonacionResponse update(Long id, DonacionUpdateRequest request) {
    return webApiCallerService.patch(backendUrl + "/" + id, request, DonacionResponse.class);
  }

  public PageResponse<DonacionResponse> findAllFiltered(FiltrosDonacionDTO filtros, Integer page, Integer size) {
    UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(backendUrl)
        .queryParam("page", page)
        .queryParam("size", size);

    if (filtros.idDonanteHumano() != null) builder.queryParam("idDonanteHumano", filtros.idDonanteHumano());
    if (filtros.idDonanteJuridico() != null) builder.queryParam("idDonanteJuridico", filtros.idDonanteJuridico());
    if (filtros.estadoDonacion() != null && !filtros.estadoDonacion().isEmpty()) builder.queryParam("estadoDonacion", filtros.estadoDonacion());
    if (filtros.idCategoria() != null) builder.queryParam("idCategoria", filtros.idCategoria());
    if (filtros.idSubcategoria() != null) builder.queryParam("idSubcategoria", filtros.idSubcategoria());
    if (filtros.idNecesidad() != null) builder.queryParam("idNecesidad", filtros.idNecesidad());
    if (filtros.idEntidad() != null) builder.queryParam("idEntidad", filtros.idEntidad());
    if (filtros.desde() != null) builder.queryParam("desde", filtros.desde()); 
    if (filtros.hasta() != null) builder.queryParam("hasta", filtros.hasta());
    if (filtros.texto() != null && !filtros.texto().isBlank()) builder.queryParam("texto", filtros.texto().trim());

    String urlFinal = builder.toUriString();
    //return webApiCallerService.getList(urlFinal, DonacionResponse.class);
    return webApiCallerService.getPage(urlFinal, new ParameterizedTypeReference<PageResponse<DonacionResponse>>() {});
  }

  @Deprecated
  public List<DonacionResponse> findAllFiltered(FiltrosDonacionDTO filtros) {
    List<DonacionResponse> donaciones = new ArrayList<>();
    int pagina = 0;
    PageResponse<DonacionResponse> respuesta;
    do {
      respuesta = findAllFiltered(filtros, pagina++, 100);
      if (respuesta != null && respuesta.content() != null) {
        donaciones.addAll(respuesta.content());
      }
    } while (respuesta != null && pagina < respuesta.totalPages());
    return donaciones;
  }

  public MetricasDonacionesResponse obtenerMetricas(java.time.LocalDate desde, java.time.LocalDate hasta) {
    UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(backendUrl + "/metricas");
    if (desde != null) builder.queryParam("desde", desde);
    if (hasta != null) builder.queryParam("hasta", hasta);
    return webApiCallerService.get(builder.toUriString(), MetricasDonacionesResponse.class);
  }

  public MetricasDonacionesDonanteResponse obtenerMetricasDonante(Long donanteId, String tipoDonante) {
    String url = UriComponentsBuilder.fromUriString(backendUrl + "/metricas/donante")
        .queryParam("donanteId", donanteId)
        .queryParam("tipoDonante", tipoDonante)
        .toUriString();
    return webApiCallerService.get(url, MetricasDonacionesDonanteResponse.class);
  }

  public MetricasLandingResponse obtenerMetricasLanding() {
    return webApiCallerService.getPublic(backendUrl + "/metricas/landing", MetricasLandingResponse.class);
  }

  public List<DonacionResponse> findAllById(List<Long> ids) {
    String url = UriComponentsBuilder.fromUriString(backendUrl).queryParam("ids", ids).toUriString();
    return webApiCallerService.getList(url, DonacionResponse.class);
  }

  public void delete(Long id) {
    webApiCallerService.delete(backendUrl + "/" + id);
  }
}