package ar.edu.utn.frba.ddsi.logistica.services;

import ar.edu.utn.frba.ddsi.logistica.dto.viaje.ViajeResponse;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Ubicacion;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ViajeService {
  Page<ViajeResponse> getAll(Boolean activo, Long entidadId, Long humanoId, Long juridicaId, Pageable pageable);
  List<ViajeResponse> getAllByEntregasIds(List<String> ids);
  List<ViajeResponse> getAllByDonacionesIds(List<Long> entregaId);
  ViajeResponse getById(String id);
  ViajeResponse getByPatente(String patente);
  void actualizarViaje(String patente, Ubicacion nuevaUbicacion);
}
