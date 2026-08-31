package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.ReferenciaDonante;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public interface DonacionRepository extends JpaRepository<DonacionSegmentada, Long> {

  // JpaRepository ya tiene un método llamado findAllById(Iterable),
  // pero para no romper tu service, hacemos un puente con el nombre que ya usabas.
  default List<DonacionSegmentada> findAllByIds(List<Long> ids) {
    return findAllById(ids);
  }

  // Mantenemos tu lógica exacta filtrando en memoria usando el findAll() de Hibernate
  default List<DonacionSegmentada> getAllFiltered(FiltrosDonacion filtros) {
    LocalDateTime fechaInicio = (filtros.getDesde() != null) ? filtros.getDesde().atStartOfDay() : null;
    LocalDateTime fechaFinal = (filtros.getHasta() != null) ? filtros.getHasta().atTime(LocalTime.MAX) : null;

    return findAll().stream()
        .filter(d -> filtros.getIdDonante() == null ||
            d.obtenerIdDonante().equals(filtros.getIdDonante()))
        .filter(d -> filtros.getEstadoDonacion() == null ||
            d.estadoActual().getEstadoDonacion() == filtros.getEstadoDonacion())
        .filter(d -> filtros.getIdSubcategoria() == null ||
            d.getSubCategoria().getId().equals(filtros.getIdSubcategoria()))
        .filter(d -> filtros.getIdNecesidad() == null ||
            (d.getNecesidadAsignada() != null && d.getNecesidadAsignada().getId().equals(filtros.getIdNecesidad())))
        .filter(d -> filtros.getIdEntidad() == null ||
            (d.obtenerEntidadAsignada() != null && d.obtenerEntidadAsignada().getId().equals(filtros.getIdEntidad())))
        .filter(d -> fechaInicio == null ||
            !d.fechaRegistro().isBefore(fechaInicio))
        .filter(d -> fechaFinal == null ||
            !d.fechaRegistro().isAfter(fechaFinal))
        .collect(Collectors.toList());
  }

  default Set<ReferenciaDonante> obtenerReferenciasDonantesActivosDesde(LocalDate desde) {
    LocalDateTime inicio = desde.atStartOfDay();
    return findAll().stream()
        .filter(d -> !d.fechaRegistro().isBefore(inicio))
        .map(DonacionSegmentada::obtenerReferenciaDonante)
        .collect(Collectors.toSet());
  }

  default Integer cantidadDeBienesAsignadosANecesidad(Long idNecesidad) {
    FiltrosDonacion filtroNecesidad = new FiltrosDonacion();
    filtroNecesidad.setIdNecesidad(idNecesidad);

    return getAllFiltered(filtroNecesidad).stream()
        .mapToInt(DonacionSegmentada::obtenerCantidadTotal)
        .sum();
  }

  default Integer contarDonacionesSegun(Long idEntidad, Long idNecesidad, EstadoDonacion estado, LocalDate desde) {
    FiltrosDonacion filtroEntidad = new FiltrosDonacion();
    filtroEntidad.setIdEntidad(idEntidad);
    filtroEntidad.setIdNecesidad(idNecesidad);
    filtroEntidad.setEstadoDonacion(estado);
    filtroEntidad.setDesde(desde);

    return getAllFiltered(filtroEntidad).size();
  }
}