package ar.edu.utn.frba.ddsi.frontend.services.impl;

import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion.LoteDeDonacionRequest;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion.LoteDeDonacionResponse;
import ar.edu.utn.frba.ddsi.frontend.services.LoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LoteServiceImpl implements LoteService {


  @Override
  public LoteDeDonacionResponse create(LoteDeDonacionRequest loteDeDonacion) {
    return null;
  }
}
