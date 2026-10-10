package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.CambioEstadoDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.CambioEstadoDonacionesRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionUpdateRequest;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;
import java.time.LocalDate;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.MetricasDonacionesResponse;
import java.util.List;

public interface DonacionService {
  List<DonacionResponse> getAllById(List<Long> ids);
  DonacionResponse getById(Long idDonacion);
  DonacionResponse updateById(Long id, DonacionUpdateRequest request);
  List<DonacionResponse> cambiarEstadoDonacionesPorId(CambioEstadoDonacionesRequest request);
  List<DonacionResponse> getAllFiltered(FiltrosDonacion filtros);
  MetricasDonacionesResponse obtenerMetricas(LocalDate desde, LocalDate hasta);
  long[] obtenerMetricasGlobales();
  void delete(Long id);
}