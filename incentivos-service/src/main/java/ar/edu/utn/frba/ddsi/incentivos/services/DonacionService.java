package ar.edu.utn.frba.ddsi.incentivos.services;

import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.NovedadDonacionesDTO;
import java.util.List;

public interface DonacionService {
  void recibirNovedad(NovedadDonacionesDTO request);

  void recibirDonaciones(List<DonacionResponse> donaciones);
}
