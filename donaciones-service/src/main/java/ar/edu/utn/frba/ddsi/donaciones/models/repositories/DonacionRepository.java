package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.ReferenciaDonante;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface DonacionRepository {
  List<DonacionSegmentada> findAll();
  Optional<DonacionSegmentada> findById(Long idDonacion);
  DonacionSegmentada save(DonacionSegmentada donacionSegmentadaAGuardar);
  void delete(DonacionSegmentada donacionSegmentadaABorrar);
  List<DonacionSegmentada> getAllFiltered(FiltrosDonacion filtros);
  List<DonacionSegmentada> saveAll(List<DonacionSegmentada> donaciones);
  Set<ReferenciaDonante> obtenerReferenciasDonantesActivosDesde(LocalDate desde);
  List<DonacionSegmentada> findAllByIds(List<Long> ids);
  Integer contarDonacionesSegun(Long idEntidad, Long idNecesidad, EstadoDonacion estado, LocalDate desde);
  Integer cantidadDeBienesAsignadosANecesidad(Long idNecesidad);
}
