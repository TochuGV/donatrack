package ar.edu.utn.frba.ddsi.frontend.services;


import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion.CambioEstadoDonacionRequest;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion.FiltrosDonacionDTO;
import java.util.List;

public interface DonacionService {
  DonacionResponse findById(Long idDonacion);
  DonacionResponse update(Long id, CambioEstadoDonacionRequest request);
  List<DonacionResponse> findAllFiltered(FiltrosDonacionDTO filtros);
  void delete(Long id);
}
