package ar.edu.utn.frba.ddsi.frontend.backend.incentivos.services;

import ar.edu.utn.frba.ddsi.frontend.common.services.internal.WebApiCallerService;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.donacion.NovedadDonacionesDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NovedadDonacionService {
  private final WebApiCallerService webApiCallerService;
  @Value("${incentivos.service.url}/novedades")
  private String backendUrl;

  public void recibirNovedad(NovedadDonacionesDTO request) {
    webApiCallerService.post(backendUrl + "/donaciones", request, String.class);
  }
}
