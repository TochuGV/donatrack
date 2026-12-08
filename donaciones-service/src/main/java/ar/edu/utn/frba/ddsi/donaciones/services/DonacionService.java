package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.CambioEstadoDonacionesRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionUpdateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.MetricasDonacionesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.MetricasDonanteDonacionesResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.landing.MetricasLandingResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.TipoDonante;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface DonacionService {
  List<DonacionResponse> getAllById(List<Long> ids);
  DonacionResponse getById(Long idDonacion);
  MetricasDonacionesResponse obtenerMetricas(LocalDate desde, LocalDate hasta);
  MetricasDonanteDonacionesResponse obtenerMetricasDonante(Long donanteId, TipoDonante tipoDonante);
  MetricasLandingResponse obtenerMetricasLanding();
  Page<DonacionResponse> getAllFiltered(FiltrosDonacion filtros, Pageable pageable);
  //List<DonacionResponse> getAllFilteredList(FiltrosDonacion filtros);
  DonacionResponse updateById(Long id, DonacionUpdateRequest request);
  List<DonacionResponse> cambiarEstadoDonacionesPorId(CambioEstadoDonacionesRequest request);
  void delete(Long id);
}