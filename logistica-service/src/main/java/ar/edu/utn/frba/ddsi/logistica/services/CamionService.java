package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.dto.camion.CamionRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.camion.CamionResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.camion.CamionUpdateRequest;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import java.util.List;

public interface CamionService {
  List<CamionResponse> getAll();
  CamionResponse getById(Long idCamion);
  CamionResponse registrarCamion(CamionRequest request);
  CamionResponse cambiarChofer(Long idCamion, CamionUpdateRequest request);
  void delete(Long idCamion);

}
