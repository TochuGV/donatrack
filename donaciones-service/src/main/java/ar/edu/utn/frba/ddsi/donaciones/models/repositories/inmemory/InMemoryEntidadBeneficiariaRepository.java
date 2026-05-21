package ar.edu.utn.frba.ddsi.donaciones.models.repositories.inmemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class InMemoryEntidadBeneficiariaRepository implements EntidadBeneficiariaRepository {
  private final List<EntidadBeneficiaria> entidades = new ArrayList<>();
  private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

  @Override
  public List<EntidadBeneficiaria> findAll() {
    return new ArrayList<>(entidades);
  }

  @Override
  public Optional<EntidadBeneficiaria> findById(Long id) {

    return entidades.stream().filter(entidad -> entidad.getEntidadId().equals(id)).findFirst();
  }

  @Override
  public EntidadBeneficiaria save(EntidadBeneficiaria entidad) {
    if(entidad.getEntidadId() != null) {
      entidad.setEntidadId(generadorId.siguiente());
      entidades.add(entidad);
    }
    return entidad;
  }
  
  @Override
  public Optional<EntidadBeneficiaria> delete(Long idEntidad) {
    Optional<EntidadBeneficiaria> entidadABorrar = this.findById(idEntidad);

    if (entidadABorrar.isPresent()) {
      entidades.removeIf(entidad -> entidad.getEntidadId().equals(idEntidad));
      return entidadABorrar;
    }
    return Optional.empty();
  }
}