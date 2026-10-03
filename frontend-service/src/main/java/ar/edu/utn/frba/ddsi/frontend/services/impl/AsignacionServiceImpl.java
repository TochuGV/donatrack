package ar.edu.utn.frba.ddsi.frontend.services.impl;

import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion.CandidatosAsignacionResponse;
import ar.edu.utn.frba.ddsi.frontend.services.AsignacionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AsignacionServiceImpl implements AsignacionService {

  @Override
  public List<CandidatosAsignacionResponse> obtenerRankingsDelDia() {
    return List.of();
  }

  @Override
  public void confirmarAsignacion(Long idDonacion, Long idNecesidadElegida) {

  }
}
