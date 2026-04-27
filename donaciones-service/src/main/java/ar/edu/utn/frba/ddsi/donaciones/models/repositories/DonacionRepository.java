package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;

import java.util.List;
import java.util.Optional;

public interface DonacionRepository {
  List<Donacion> findAll();
  Optional<Donacion> findById(Long idDonacion);
  //List<Donacion> findByIdDonante(Long idDonante);
  Optional<Donacion> patchEstadoById(Long idDonacion, EstadoDonacion nuevoEstado);
  Donacion save(Donacion donacionAGuardar);
  Optional<Donacion>  deleteById(Long idDonacion);
  List<Donacion> getAllFiltered(FiltrosDonacion filtros);
  List<Donacion> saveAll(List<Donacion> donaciones);
}
