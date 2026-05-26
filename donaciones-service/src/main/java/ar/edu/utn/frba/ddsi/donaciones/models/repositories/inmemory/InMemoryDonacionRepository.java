package ar.edu.utn.frba.ddsi.donaciones.models.repositories.inmemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIdSecuencial;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static java.util.stream.Collectors.toList;

@Repository
public class InMemoryDonacionRepository implements DonacionRepository {
  private final List<DonacionSegmentada> donaciones = new ArrayList<>();
  private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

  @Override
  public List<DonacionSegmentada> findAll(){
    return new ArrayList<>(donaciones);
  }

  @Override
  public Optional<DonacionSegmentada> findById(Long idDonacionBuscada){
    return this.donaciones.stream().filter(donacion -> donacion.getIdDonacion().equals(idDonacionBuscada)).findFirst();
  }

  /*
    @Override
    public List<Donacion> findByIdDonante(Long idDonante) {
      return donaciones.stream()
          .filter(donacion -> donacion.getIdDonante().equals(idDonante))
          .toList();
      // Si no encuentra nada, devuelve una lista vacía [], y el que llama al método verifica con .isEmpty()
    }
  */

  @Override
  public DonacionSegmentada save(DonacionSegmentada nuevaDonacionSegmentada){
    if (nuevaDonacionSegmentada.getIdDonacion() == null) {
      nuevaDonacionSegmentada.setIdDonacion(generadorId.siguiente());
      donaciones.add(nuevaDonacionSegmentada);
      return nuevaDonacionSegmentada;
    }
    delete(nuevaDonacionSegmentada);
    donaciones.add(nuevaDonacionSegmentada);
    return nuevaDonacionSegmentada;
  }

  @Override
  public List<DonacionSegmentada> saveAll(List<DonacionSegmentada> nuevasDonaciones){
    nuevasDonaciones.forEach(this::save);
    return nuevasDonaciones;
  }

 /* @Override
  public Optional<DonacionSegmentada> patchEstadoById(Long idDonacion, EstadoDonacion nuevoEstado, String motivo){
    Optional<DonacionSegmentada> donacionAModificar = this.findById(idDonacion);

    if (donacionAModificar.isPresent()) {
      donacionAModificar.get().cambiarEstado(nuevoEstado, motivo);
      return donacionAModificar;
    }

    return Optional.empty();
  }*/

  @Override
  public void delete(DonacionSegmentada donacionSegmentadaABorrar){
    if (donacionSegmentadaABorrar.getIdDonacion() == null) {
      return;
    }
    donaciones.removeIf(d -> d.getIdDonacion().equals(donacionSegmentadaABorrar.getIdDonacion()));
  }

  @Override
  public List<DonacionSegmentada> getAllFiltered(FiltrosDonacion filtros) {
    //paginación en un futuro?
    LocalDateTime fechaInicio = (filtros.getDesde() != null) ? filtros.getDesde().atStartOfDay() : null;
    LocalDateTime fechaFinal = (filtros.getHasta() != null) ? filtros.getHasta().atTime(LocalTime.MAX) : null;
    return donaciones.stream()
        .filter(d -> filtros.getIdDonante() == null ||
            d.obtenerIdDonante().equals(filtros.getIdDonante()))
        .filter(d -> filtros.getEstadoDonacion() == null ||
            d.estadoActual().getEstadoDonacion() == filtros.getEstadoDonacion())
        .filter(d -> filtros.getIdSubcategoria() == null ||
            d.getSubCategoria().getIdSubcategoria().equals(filtros.getIdSubcategoria()))
        // Chequeamos tres cosas: Si el filtro tiene la necesidad, si la donacion tiene necesidad asignada y si la tiene, entonces se aplica el filtro.
        .filter(d -> filtros.getIdNecesidad() == null ||
            (d.getNecesidadAsignada() != null && d.getNecesidadAsignada().getId().equals(filtros.getIdNecesidad())))
        .filter(d -> filtros.getIdEntidad() == null ||
            d.obtenerEntidadAsignada().getId().equals(filtros.getIdEntidad()))
        .filter(d -> fechaInicio == null ||
            !d.fechaRegistro().isBefore(fechaInicio))
        .filter(d -> fechaFinal == null ||
            !d.fechaRegistro().isAfter(fechaFinal))
        .collect(toList());
  }

  @Override
  public Integer contarPorEntidadYEstado(Long idEntidad, EstadoDonacion estado, LocalDate desde) {
    FiltrosDonacion filtroEntidad = new FiltrosDonacion();
    filtroEntidad.setIdEntidad(idEntidad);
    filtroEntidad.setEstadoDonacion(estado);
    filtroEntidad.setDesde(desde);
    List<DonacionSegmentada> donaciones = this.getAllFiltered(filtroEntidad);
    return donaciones.size();
  }
}

