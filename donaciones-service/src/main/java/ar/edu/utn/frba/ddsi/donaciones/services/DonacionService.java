package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.CambiarEstadoDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.LoteDeDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.LoteDeDonacion;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;

import java.util.List;

public interface DonacionService {
  LoteDeDonacion registrarCarga(LoteDeDonacionRequest loteDeDonacion);
  List<DonacionResponse> getAllDonaciones();
  //List<DonacionResponse> getDonacionesPorIdDonante(long idDonante);
  List<DonacionResponse> getAllFilteredDonaciones(FiltrosDonacion filtros);
  DonacionResponse getDonacionPorId(Long idDonacion);
  DonacionResponse cambiarEstadoDonacionPorId(Long idDonacion, CambiarEstadoDonacionRequest request);
  DonacionResponse deleteById(Long idDonacion);
  Long getIdDonantePorIdDonacion(Long idDonacion);
}
