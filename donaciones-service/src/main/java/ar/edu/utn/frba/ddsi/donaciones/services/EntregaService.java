package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.entrega.EntregaResponse;
import java.util.List;

public interface EntregaService {
  public List<EntregaResponse> obtenerEntregasDelDia();
}
