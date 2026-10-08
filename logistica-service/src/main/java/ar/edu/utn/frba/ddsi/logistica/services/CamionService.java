package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.dto.camion.MetricasCamionesResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.camion.CamionRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.camion.CamionResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.camion.CamionUpdateRequest;
import java.util.List;

public interface CamionService {
  List<CamionResponse> getAll();
  CamionResponse getById(String id);
  CamionResponse registrarCamion(CamionRequest request);
  CamionResponse actualizarChofer(String id, CamionUpdateRequest request);
  void delete(String id);
  MetricasCamionesResponse obtenerMetricas();
}
