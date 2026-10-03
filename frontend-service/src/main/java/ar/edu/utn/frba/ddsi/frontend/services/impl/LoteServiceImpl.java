package ar.edu.utn.frba.ddsi.frontend.services.impl;

import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion.LoteDeDonacionRequest;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion.LoteDeDonacionResponse;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.frontend.services.LoteService;
import ar.edu.utn.frba.ddsi.frontend.services.internal.WebApiCallerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LoteServiceImpl implements LoteService {
  private final WebApiCallerService webApiCallerService;
  @Value("${donaciones.service.url}/donaciones")
  private String backendUrl;

  @Override
  public LoteDeDonacionResponse create(LoteDeDonacionRequest loteDeDonacion) {
    return webApiCallerService.post(backendUrl, loteDeDonacion, LoteDeDonacionResponse.class);
  }
}
