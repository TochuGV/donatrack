package ar.edu.utn.frba.ddsi.incentivos.services;

import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.NotificacionDonacionDTO;

public interface DonacionService {
  void recibirNotificacion(NotificacionDonacionDTO request);
}
