package ar.edu.utn.frba.ddsi.donaciones.models.repositories.inmemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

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
    return necesidades.stream().filter(necesidad -> necesidad.getId().equals(id)).findFirst();
  }

  @Override
  public List<Necesidad> buscarNecesidadesActivas(){
    return necesidades.stream().filter(necesidad -> necesidad.getEstaActiva()).toList();
  }

  @Override
  public Necesidad save(Necesidad necesidad) {
    if (necesidad.getId() == null) {
      necesidad.setId(generadorId.siguiente());
      necesidades.add(necesidad);
    }
    return necesidad;
  }

  @Override
  public void delete(Necesidad necesidad) {
    necesidades.removeIf(c -> c.getId().equals(necesidad.getId()));
  }

  @Override
  public void deleteByEntidadBeneficiaria(EntidadBeneficiaria entidad) {
    this.necesidades.removeIf(necesidad ->
        necesidad.getEntidadBeneficiaria().equals(entidad)
    );
  }

}