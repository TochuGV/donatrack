package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI.RoutingResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.ruta.RutaResponse;
import java.util.List;

public interface RutaService {
  List<RutaResponse> getAll();
  RutaResponse getById(Long id);
  void generarRutas();
  void procesarRutasGeneradas(RoutingResponse payload);
}
