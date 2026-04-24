package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.CargaUnica;

public interface DonacionService {
  void segmentarCarga(CargaUnica cargaUnica);
  void actualizarDonacionesDe(long idDonante);
}
