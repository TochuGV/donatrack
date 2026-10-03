package ar.edu.utn.frba.ddsi.frontend.services.impl;

import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion.CambioEstadoDonacionRequest;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion.FiltrosDonacionDTO;
import ar.edu.utn.frba.ddsi.frontend.services.DonacionService;
import ar.edu.utn.frba.ddsi.frontend.services.internal.WebApiCallerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DonacionServiceImpl implements DonacionService {
  private final WebApiCallerService webApiCallerService;
  @Value("${donaciones.service.url}/donaciones")
  private String backendUrl;

  @Override
  public DonacionResponse findById(Long id) {
    return webApiCallerService.get(backendUrl + id, DonacionResponse.class);
  }

  @Override
  public DonacionResponse update(Long id, CambioEstadoDonacionRequest request) {
    return webApiCallerService.patch(backendUrl + id, request, DonacionResponse.class);
  }

  @Override
  public List<DonacionResponse> findAllFiltered(FiltrosDonacionDTO filtros) {
    UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(backendUrl + "/donaciones");

    if (filtros.idDonanteHumano() != null) builder.queryParam("idDonanteHumano", filtros.idDonanteHumano());
    if (filtros.idDonanteJuridico() != null) builder.queryParam("idDonanteJuridico", filtros.idDonanteJuridico());
    if (filtros.estadoDonacion() != null && !filtros.estadoDonacion().isEmpty()) builder.queryParam("estadoDonacion", filtros.estadoDonacion());
    if (filtros.idSubcategoria() != null) builder.queryParam("idSubcategoria", filtros.idSubcategoria());
    if (filtros.idNecesidad() != null) builder.queryParam("idNecesidad", filtros.idNecesidad());
    if (filtros.idEntidad() != null) builder.queryParam("idEntidad", filtros.idEntidad());
    if (filtros.desde() != null) builder.queryParam("desde", filtros.desde()); 
    if (filtros.hasta() != null) builder.queryParam("hasta", filtros.hasta());

    String urlFinal = builder.toUriString();
    return webApiCallerService.getList(urlFinal, DonacionResponse.class);
  }

  @Override
  public void delete(Long id) {
    webApiCallerService.delete(backendUrl + id);
  }
}