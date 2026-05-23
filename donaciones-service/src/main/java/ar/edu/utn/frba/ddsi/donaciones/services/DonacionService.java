package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.CambiarEstadoDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.LoteDeDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.LoteDeDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;

import java.util.List;

public interface DonacionService {
  LoteDeDonacionResponse registrarCarga(LoteDeDonacionRequest loteDeDonacion);
  List<DonacionResponse> getAllDonaciones();
  //List<DonacionResponse> getDonacionesPorIdDonante(long idDonante);
  List<DonacionResponse> getAllFilteredDonaciones(FiltrosDonacion filtros);
  DonacionResponse getDonacionPorId(Long idDonacion);
  DonacionResponse cambiarEstadoDonacionPorId(Long idDonacion, CambiarEstadoDonacionRequest request);
  DonacionResponse delete(Long idDonacion);
  Long getIdDonantePorIdDonacion(Long idDonacion);
}
