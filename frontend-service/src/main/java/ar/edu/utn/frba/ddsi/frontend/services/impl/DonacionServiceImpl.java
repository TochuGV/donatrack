package ar.edu.utn.frba.ddsi.frontend.services.impl;

import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion.CambioEstadoDonacionRequest;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion.FiltrosDonacionDTO;
import ar.edu.utn.frba.ddsi.frontend.services.DonacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DonacionServiceImpl implements DonacionService {

  @Override
  public DonacionResponse findById(Long idDonacion) {
    return null;
  }

  @Override
  public DonacionResponse update(Long id, CambioEstadoDonacionRequest request) {
    return null;
  }

  @Override
  public List<DonacionResponse> findAllFiltered(FiltrosDonacionDTO filtros) {
    return List.of();
  }

  @Override
  public void delete(Long id) {

  }
}