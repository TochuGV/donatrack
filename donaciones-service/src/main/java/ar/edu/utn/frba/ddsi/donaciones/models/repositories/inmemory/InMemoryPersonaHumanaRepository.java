/*
package ar.edu.utn.frba.ddsi.donaciones.models.repositories.inmemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.documento.TipoDocumento;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaHumanaRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryPersonaHumanaRepository implements PersonaHumanaRepository {
  private final List<PersonaHumana> donantes = new ArrayList<>();
  private final AtomicLong idGenerator = new AtomicLong(1);

  @Override
  public List<PersonaHumana> findAll() {
    return new ArrayList<>(donantes);
  }

  @Override
  public Optional<PersonaHumana> findById(Long id) {
    return donantes.stream().filter(d -> d.getId().equals(id)).findFirst();
  }

  @Override
  public Optional<PersonaHumana> findByDocumento(TipoDocumento tipo, String valor) {
    return donantes.stream().filter(
            d -> d.getDocumento().getValor().equals(valor) &&
            d.getDocumento().getTipo() == tipo)
            .findFirst();
  }

  @Override
  public Optional<PersonaHumana> findByMedioContacto(String valor) {
    return donantes.stream()
            .filter(donante -> donante.obtenerMediosContacto().stream()
                    .anyMatch(medio -> medio.getValor().equalsIgnoreCase(valor))
            )
            .findFirst();
  }


  @Override
  public PersonaHumana save(PersonaHumana donante) {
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
  public void delete(PersonaHumana donante) {
    donantes.removeIf(c -> c.getId().equals(donante.getId()));
  }
}*/