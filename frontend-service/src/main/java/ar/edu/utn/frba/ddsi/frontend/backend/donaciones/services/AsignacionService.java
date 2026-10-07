package ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services;

import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion.CandidatosAsignacionResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.frontend.common.WebApiCallerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AsignacionService {
  private final WebApiCallerService webApiCallerService;
  @Value("${donaciones.service.url}/asignaciones")
  private String backendUrl;

  public List<CandidatosAsignacionResponse> obtenerRankingsDelDia() {
    return webApiCallerService.getList(backendUrl + "/rankings", CandidatosAsignacionResponse.class);
  }

  public DonacionResponse confirmarAsignacion(Long idDonacion, Long idNecesidadElegida) {
    UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(backendUrl + "/" + idDonacion);
    builder.queryParam("idNecesidadElegida", idNecesidadElegida);
    String urlFinal = builder.toUriString();
    return webApiCallerService.patchNoBody(urlFinal, DonacionResponse.class);
  }
}
