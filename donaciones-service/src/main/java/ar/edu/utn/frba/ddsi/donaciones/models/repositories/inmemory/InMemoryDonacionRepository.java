package ar.edu.utn.frba.ddsi.donaciones.models.repositories.inmemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIdSecuencial;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;
import org.springframework.stereotype.Repository;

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
    if(nuevaDonacionSegmentada.getIdDonacion() != null) {
      nuevaDonacionSegmentada.setIdDonacion(generadorId.siguiente());
      donaciones.add(nuevaDonacionSegmentada);
    }
    return nuevaDonacionSegmentada;
  }

  @Override
  public List<DonacionSegmentada> saveAll(List<DonacionSegmentada> nuevasDonaciones){
    nuevasDonaciones.forEach(this::save);
    return nuevasDonaciones;
  }

  @Override
  public Optional<DonacionSegmentada> patchEstadoById(Long idDonacion, EstadoDonacion nuevoEstado, String motivo){
    Optional<DonacionSegmentada> donacionAModificar = this.findById(idDonacion);

    if (donacionAModificar.isPresent()) {
      donacionAModificar.get().cambiarEstado(nuevoEstado, motivo);
      return donacionAModificar;
    }

    return Optional.empty();
  }

  @Override
  public Optional<DonacionSegmentada> delete(Long idDonacion){
    //Retorna true si remueve algo
    Optional<DonacionSegmentada> donacionABorrar = this.findById(idDonacion);

    if (donacionABorrar.isPresent()) {
      donaciones.removeIf(donacion -> donacion.getIdDonacion().equals(idDonacion));
      return donacionABorrar;
    }
    return Optional.empty();
  }

  @Override
  public List<DonacionSegmentada> getAllFiltered(FiltrosDonacion filtros) {
    return donaciones.stream()
        .filter(d -> filtros.getIdDonante() == null ||
            d.obtenerIdDonante().equals(filtros.getIdDonante()))
        .filter(d -> filtros.getEstadoDonacion() == null ||
            d.estadoActual().getEstadoDonacion() == filtros.getEstadoDonacion())
        .filter(d -> filtros.getSubCategoria() == null ||
            d.getSubCategoria().equals(filtros.getSubCategoria()))
        .filter(d -> filtros.getIdNecesidad() == null ||
            d.getNecesidadAsignada().getId().equals(filtros.getIdNecesidad()))
        .filter(d -> filtros.getEntidadBeneficiaria() == null ||
            d.obtenerEntidadAsignada().equals(filtros.getEntidadBeneficiaria()))
        .filter(d -> filtros.getFechaDespues() == null ||
            d.fechaRegistro().after(filtros.getFechaDespues()))
        .collect(toList());
  }
}

