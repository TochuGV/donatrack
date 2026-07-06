package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI.RoutingResponse;

public interface RutaService {
  void generarRutas();
  void procesarRutasGeneradas(RoutingResponse payload);
}
