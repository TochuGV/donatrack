package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DonacionRepository {
  List<DonacionSegmentada> findAll();
  Optional<DonacionSegmentada> findById(Long idDonacion);
  //List<Donacion> findByIdDonante(Long idDonante);
  //Optional<DonacionSegmentada> patchEstadoById(Long idDonacion, EstadoDonacion nuevoEstado, String motivo);
  DonacionSegmentada save(DonacionSegmentada donacionSegmentadaAGuardar);
  void delete(DonacionSegmentada donacionSegmentadaABorrar);
  List<DonacionSegmentada> getAllFiltered(FiltrosDonacion filtros);
  List<DonacionSegmentada> saveAll(List<DonacionSegmentada> donaciones);
  List<DonacionSegmentada> findAllByIds(List<Long> ids);
  Integer contarDonacionesSegun(Long idEntidad, Long idNecesidad, EstadoDonacion estado, LocalDate desde);
  Integer cantidadDeBienesAsignadosANecesidad(Long idNecesidad);
}
