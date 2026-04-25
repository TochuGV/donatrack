package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.CargaUnica;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;

import java.util.List;

public interface DonacionService {
  void segmentarCarga(CargaUnica cargaUnica);
  List<DonacionResponse> getAllDonaciones();
  List<Donacion> getDonacionesPorIdDonante(long idDonante);
  //List<Donacion> getAllFilteredDonaciones();
  Donacion getDonacionPorId(Long idDonacion);
  Donacion cambiarEstadoDonacionPorId(Long idDonacion, EstadoDonacion nuevoEstado);
  Donacion deleteById(Long idDonacion);
  Long getIdDonantePorIdDonacion(Long idDonacion);
}
