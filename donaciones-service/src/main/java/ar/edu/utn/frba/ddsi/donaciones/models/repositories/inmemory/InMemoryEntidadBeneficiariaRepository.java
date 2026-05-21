package ar.edu.utn.frba.ddsi.donaciones.models.repositories.inmemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.EntidadBeneficiariaRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class InMemoryEntidadBeneficiariaRepository implements EntidadBeneficiariaRepository {
  private final List<EntidadBeneficiaria> entidades = new ArrayList<>();

  @Override
  public List<EntidadBeneficiaria> findAll() {
    return null;
  }

  @Override
  public Optional<EntidadBeneficiaria> findById(Long id) {
    return Optional.empty();
  }

  @Override
  public EntidadBeneficiaria save(EntidadBeneficiaria entidad) {
    return null;
  }
  
  @Override
  public void delete(Long id) {

  }
}