package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.SubCategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.CargaUnica;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.DonacionService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.toList;


@Service
public class DonacionServiceImpl implements DonacionService {

  private final DonacionRepository donacionRepository;

  public DonacionServiceImpl(DonacionRepository donacionRepository) {
    this.donacionRepository = donacionRepository;
  }

  public record ClaveAgrupacion(SubCategoria subCategoria, String clave){}

  @Override
  public void segmentarCarga(CargaUnica cargaUnica) {
    long IdDonante = cargaUnica.getIdDonante();
    // a partir de una carga, separamos por subcategoria, y dentro de subcategoria, por clave de estado
    // si es perecible, por fecha, si es utilizable, por uso.
    Map<ClaveAgrupacion, List<ItemBien>> grupos = new HashMap<>();
    //creamos un diccionario, con una clave agrupacion (subcategoria y clave) y una lista de itembienes
    for (ItemBien item : cargaUnica.getBienes()) {
      ClaveAgrupacion clave = item.conseguirClaveAgrupacion();
      grupos.computeIfAbsent(clave, claveA -> new ArrayList<>()).add(item);
    }

    List<Donacion> donaciones = grupos.entrySet().stream()
        .map(e -> new Donacion(
            e.getValue(),
            e.getValue().getFirst().conseguirSubcategoria(),
            IdDonante))
        .collect(toList());

    // Lo devolvemos o no? Se pasa solamente al repositorio?
    // TODO
  }


  @Override
  public List<DonacionResponse> getAllDonaciones() {
    return donacionRepository.findAll().stream().map(this::toResponse).toList();
  }

  private DonacionResponse toResponse(Donacion donacion) {
    return new DonacionResponse(
      donacion.getIdDonacion(),
      donacion.getBienes(),
      donacion.getSubCategoria(),
      donacion.getEstadoDonacion(),
      donacion.getIdDonante(),
      donacion.getFechaRegistro()
    );
  }

  @Override
  public List<Donacion> getDonacionesPorIdDonante(long idDonante) {
    return donacionRepository.findByIdDonante(idDonante);
  }

  @Override
  public Donacion getDonacionPorId(Long idDonacion) {
    return donacionRepository.findById(idDonacion).get();
  }

  @Override
  public Donacion cambiarEstadoDonacionPorId(Long idDonacion, EstadoDonacion nuevoEstado) {
    return donacionRepository.patchEstadoById(idDonacion, nuevoEstado).get();
  }

  @Override
  public Donacion deleteById(Long idDonacion) {
    return donacionRepository.deleteById(idDonacion).get();
  }

  @Override
  public Long getIdDonantePorIdDonacion(Long idDonacion) {
    return donacionRepository.findById(idDonacion).get().getIdDonante();
  }

  /* TODO: bonus
  @Override
  public List<Donacion> getAllFilteredDonaciones(FiltrosDonacion filtros) {
    return donacionRepository.getAllFiltered(filtros)
  }*/

}
