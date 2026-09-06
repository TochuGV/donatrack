package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.dto.ruta.RequestIdRutaResponse;
import java.util.List;

public interface RequestIdRutaService {
  List<RequestIdRutaResponse> getAll();
  List<RequestIdRutaResponse> getAllPendientes();
}
