package ar.edu.utn.frba.ddsi.incentivos.services;

import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.NovedadDonacionesDTO;

public interface DonacionService {
  void recibirNovedad(NovedadDonacionesDTO request);
}
