/*package ar.edu.utn.frba.ddsi.donaciones.models.repositories.inmemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.documento.TipoDocumento;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaJuridicaRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryPersonaJuridicaRepository implements PersonaJuridicaRepository {
  private final List<PersonaJuridica> donantes = new ArrayList<>();
  private final AtomicLong idGenerator = new AtomicLong(1);

  @Override
  public List<PersonaJuridica> findAll() {
    return new ArrayList<>(donantes);
  }

  @Override
  public Optional<PersonaJuridica> findById(Long id) {
    return donantes.stream().filter(d -> d.getId().equals(id)).findFirst();
  }

  @Override
  public Optional<PersonaJuridica> findByDocumento(TipoDocumento tipo, String valor) {
    return donantes.stream().filter(
                    d -> d.getDocumento().getValor().equals(valor) &&
                            d.getDocumento().getTipo() == tipo)
            .findFirst();
  }

  @Override
  public Optional<PersonaJuridica> findByMedioContacto(String valor) {
    return donantes.stream()
            .filter(donante -> donante.obtenerMediosContacto().stream()
                    .anyMatch(medio -> medio.getValor().equalsIgnoreCase(valor))
            )
            .findFirst();
  }


  @Override
  public PersonaJuridica save(PersonaJuridica donante) {
    if (donante.getId() == null) {
      donante.setId(idGenerator.getAndIncrement()); // TODO: Ver una forma más segura de asignar un ID.
      donantes.add(donante);
    }
    return donante;
    // La condición que se verifica es si tiene ID.
    // Si no tiene, se le asigna y se agrega a la lista.
    // Si tiene, como está en memoria, el objeto se modificó solo.
    // Por lo tanto, no es necesario realizar otra acción, simplemente se devuelve.
  }

  @Override
  public void delete(PersonaJuridica donante) {
    donantes.removeIf(c -> c.getId().equals(donante.getId()));
  }
}*/