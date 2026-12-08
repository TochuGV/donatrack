package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services;

import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.CandidatoEntidadResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.CandidatosAsignacionResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.WebApiCallerService;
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

  public List<CandidatoEntidadResponse> obtenerCandidatosParaDonacion(Long idDonacion) {
    return webApiCallerService.getList(backendUrl + "/donaciones/" + idDonacion + "/candidatos", CandidatoEntidadResponse.class);
  }

  public DonacionResponse confirmarAsignacion(Long idDonacion, Long idNecesidad) {
    UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(backendUrl + "/donaciones/" + idDonacion);
    builder.queryParam("idNecesidad", idNecesidad);
    String urlFinal = builder.toUriString();
    return webApiCallerService.patchNoBody(urlFinal, DonacionResponse.class);
  }
  public void generarRankingsDelDia() {
    webApiCallerService.postNoBody(backendUrl + "/rankings", Void.class);
  }

}
