package ar.edu.utn.frba.ddsi.frontend.services.impl;

import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion.CandidatosAsignacionResponse;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.frontend.services.AsignacionService;
import ar.edu.utn.frba.ddsi.frontend.services.internal.WebApiCallerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AsignacionServiceImpl implements AsignacionService {
  private final WebApiCallerService webApiCallerService;
  @Value("${donaciones.service.url}/asignaciones")
  private String backendUrl;

  @Override
  public List<CandidatosAsignacionResponse> obtenerRankingsDelDia() {
    return webApiCallerService.getList(backendUrl + "/rankings", CandidatosAsignacionResponse.class);
  }

  @Override
  public DonacionResponse confirmarAsignacion(Long idDonacion, Long idNecesidadElegida) {
    UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(backendUrl + "/" + idDonacion);
    builder.queryParam("idNecesidadElegida", idNecesidadElegida);
    String urlFinal = builder.toUriString();
    return webApiCallerService.patchNoBody(urlFinal, DonacionResponse.class);
  }
}
