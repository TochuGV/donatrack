package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.dto.viaje.ViajeResponse;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Ubicacion;
import java.util.List;

public interface ViajeService {
  List<ViajeResponse> getAll(Boolean activo, Long entidadId, Long humanoId, Long juridicaId);
  ViajeResponse getById(String id);
  ViajeResponse getByPatente(String patente);
  void actualizarViaje(String patente, Ubicacion nuevaUbicacion);
}
