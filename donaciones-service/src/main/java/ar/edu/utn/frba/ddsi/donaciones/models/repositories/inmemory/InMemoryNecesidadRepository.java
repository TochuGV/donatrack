package ar.edu.utn.frba.ddsi.donaciones.models.repositories.inmemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class InMemoryNecesidadRepository implements NecesidadRepository {
  private final List<Necesidad> necesidades = new ArrayList<>();
  private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

  @Override
  public List<Necesidad> findAll() {

    return new ArrayList<>(necesidades);
  }

  @Override
  public Optional<Necesidad> findById(Long id) {

    return necesidades.stream().filter(necesidad -> necesidad.getNecesidadId().equals(id)).findFirst();
  }

  @Override
  public Necesidad save(Necesidad necesidadNueva) {

    if(necesidadNueva.getNecesidadId() != null) {
      necesidadNueva.setNecesidadId(generadorId.siguiente());
      necesidades.add(necesidadNueva);
    }
    return necesidadNueva;
  }

  @Override
  public Optional<Necesidad> delete(Long id) {

    Optional<Necesidad> necesidadABorrar = this.findById(id);

    if (necesidadABorrar.isPresent()) {
      necesidades.removeIf(necesidad -> necesidad.getNecesidadId().equals(id));
      return necesidadABorrar;
    }
    return Optional.empty();

  }
}