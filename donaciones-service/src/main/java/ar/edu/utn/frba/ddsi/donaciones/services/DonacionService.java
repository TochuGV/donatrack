package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.CambiarEstadoDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.LoteDeDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.LoteDeDonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;

import java.util.List;
import java.util.Optional;

public interface DonacionService {

  List<DonacionResponse> getAll();

  //List<DonacionResponse> getPorIdDonante(long idDonante);
  List<DonacionResponse> getAllFiltered(FiltrosDonacion filtros);

  DonacionResponse getById(Long idDonacion);

  DonacionResponse cambiarEstadoDonacionPorId(Long idDonacion, CambiarEstadoDonacionRequest request);

  void delete(Long idDonacion);

  Long getIdDonantePorId(Long idDonacion);

  //List<EntregaResponse> obtenerEntregasDelDia();
}
