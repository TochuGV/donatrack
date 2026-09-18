package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.CambioEstadoDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.CambioEstadoDonacionesRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;

import java.util.List;

public interface DonacionService {
  List<DonacionResponse> getAll();
  List<DonacionResponse> getAllById(List<Long> ids);
  DonacionResponse getById(Long idDonacion);
  DonacionResponse cambiarEstadoDonacionPorId(Long id, CambioEstadoDonacionRequest request);
  List<DonacionResponse> cambiarEstadoDonacionesPorId(CambioEstadoDonacionesRequest request);
  void delete(Long id);
}
