package ar.edu.utn.frba.ddsi.frontend.services;

import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion.LoteDeDonacionRequest;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion.LoteDeDonacionResponse;

public interface LoteService {
  LoteDeDonacionResponse create(LoteDeDonacionRequest loteDeDonacion);
}
