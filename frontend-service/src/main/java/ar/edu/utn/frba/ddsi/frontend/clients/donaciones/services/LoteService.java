package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services;

import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.LoteDeDonacionRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.LoteDeDonacionResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.WebApiCallerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LoteService {
  private final WebApiCallerService webApiCallerService;
  @Value("${donaciones.service.url}/donaciones")
  private String backendUrl;

  public LoteDeDonacionResponse create(LoteDeDonacionRequest loteDeDonacion) {
    return webApiCallerService.post(backendUrl, loteDeDonacion, LoteDeDonacionResponse.class);
  }
}
