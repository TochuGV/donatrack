package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.dto.camion.MetricasCamionesResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.camion.CamionRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.camion.CamionResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.camion.CamionUpdateRequest;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


public interface CamionService {
  Page<CamionResponse> getAll(Pageable pageable);
  CamionResponse getById(String id);
  CamionResponse registrarCamion(CamionRequest request);
  CamionResponse actualizarChofer(String id, CamionUpdateRequest request);
  void delete(String id);
  MetricasCamionesResponse obtenerMetricas();
}
