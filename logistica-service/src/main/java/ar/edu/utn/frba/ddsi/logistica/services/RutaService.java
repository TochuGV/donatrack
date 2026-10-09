package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI.RoutingResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.ruta.CambioEstadoRutaRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.ruta.RequestIdRutaResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.ruta.MetricasRutasResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.ruta.RutaResponse;
import java.util.List;

public interface RutaService {
  List<RutaResponse> getAll();
  RutaResponse getById(String id);
  RutaResponse getByCamionId(String id);
  void generarRutas();
  void procesarRutasGeneradas(RoutingResponse payload);
  List<RequestIdRutaResponse> realizarPolling();
  RequestIdRutaResponse realizarPollingById(String requestId);
  RutaResponse cambiarEstadoRuta(String id, CambioEstadoRutaRequest request);
  MetricasRutasResponse obtenerMetricas();
}
