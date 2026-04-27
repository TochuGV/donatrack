package ar.edu.utn.frba.ddsi.donaciones.models.repositories.inmemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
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
  private final List<Donacion> donaciones = new ArrayList<>();
  private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

  @Override
  public List<Donacion> findAll(){
    return new ArrayList<>(donaciones);
  }

  @Override
  public Optional<Donacion> findById(Long idDonacionBuscada){
    return donaciones.stream().filter(donacion -> donacion.getIdDonacion().equals(idDonacionBuscada)).findFirst();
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
  public Donacion save(Donacion nuevaDonacion){
    nuevaDonacion.setIdDonacion(generadorId.siguiente());
    donaciones.add(nuevaDonacion);
    return nuevaDonacion;
  }

  @Override
  public List<Donacion> saveAll(List<Donacion> nuevasDonaciones){
    nuevasDonaciones.forEach(this::save);
    return nuevasDonaciones;
  }

  @Override
  public Optional<Donacion> patchEstadoById(Long idDonacion, EstadoDonacion nuevoEstado){
    Optional<Donacion> donacionAModificar = this.findById(idDonacion);

    if (donacionAModificar.isPresent()) {
      donacionAModificar.get().setEstadoDonacion(nuevoEstado);
      return donacionAModificar;
    }
    return null;
  }

  @Override
  public Optional<Donacion> deleteById(Long idDonacion){
    //Retorna true si remueve algo
    Optional<Donacion> donacionABorrar = this.findById(idDonacion);

    if (donacionABorrar.isPresent()) {
      donaciones.removeIf(donacion -> donacion.getIdDonacion().equals(idDonacion));
      return donacionABorrar;
    }
    return Optional.empty();
  }

  @Override
  public List<Donacion> getAllFiltered(FiltrosDonacion filtros) {
    return donaciones.stream()
        .filter(d -> filtros.getIdDonante() == null ||
            d.getIdDonante().equals(filtros.getIdDonante()))
        .filter(d -> filtros.getEstadoDonacion() == null ||
            d.getEstadoDonacion() == filtros.getEstadoDonacion())
        .filter(d -> filtros.getSubCategoria() == null ||
            d.getSubCategoria().equals(filtros.getSubCategoria()))
        .collect(toList());
  }
}

