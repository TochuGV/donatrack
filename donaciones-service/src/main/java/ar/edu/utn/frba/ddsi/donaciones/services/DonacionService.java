package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.*;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;

import java.util.List;

public interface DonacionService {

  List<DonacionResponse> getAll();
  List<DonacionResponse> getAllByIds(List<Long> ids);
  //List<DonacionResponse> getPorIdDonante(long idDonante);
  List<DonacionResponse> getAllFiltered(FiltrosDonacion filtros);
  DonacionResponse getById(Long idDonacion);
  DonacionResponse cambiarEstadoDonacionPorId(Long idDonacion, CambioEstadoDonacionRequest request);
  List<DonacionResponse> cambiarEstadoDonacionesPorId(CambioEstadoDonacionesRequest request);
  void delete(Long idDonacion);
  Long getIdDonantePorId(Long idDonacion);
  //List<EntregaResponse> obtenerEntregasDelDia();
}
