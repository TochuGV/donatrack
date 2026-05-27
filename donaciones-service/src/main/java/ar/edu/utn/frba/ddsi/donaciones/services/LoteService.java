package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.LoteDeDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.LoteDeDonacionResponse;

public interface LoteService {
  LoteDeDonacionResponse registrarCarga(LoteDeDonacionRequest loteDeDonacion);
}
