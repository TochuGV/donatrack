package ar.edu.utn.frba.ddsi.incentivos.models.repositories.inmemory;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.incentivos.models.repositories.DonanteRepository;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class InMemoryDonanteRepository implements DonanteRepository {
  private final List<Donante> donantes = new ArrayList<>();

  @Override
  public Optional<Donante> findById(Long id) {
    return donantes.stream().filter(d -> d.getId().equals(id)).findFirst();
  }

  @Override
  public List<Donante> findAll() {
    return new ArrayList<>(donantes);
  }
  
  @Override
  public Optional<Donante> findByTipoDonanteYId(Long id, TipoDonante tipoDonante) {
    return donantes.stream().filter(d -> d.getId().equals(id) && d.getTipoDonante().equals(tipoDonante)).findFirst();
  }

  @Override
  public Donante save(Donante donante) {
    donantes.add(donante);
    return donante;
  }
}
