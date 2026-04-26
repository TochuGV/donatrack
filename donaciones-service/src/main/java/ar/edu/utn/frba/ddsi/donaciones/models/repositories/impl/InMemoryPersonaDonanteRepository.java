package ar.edu.utn.frba.ddsi.donaciones.models.repositories.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaDonanteRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryPersonaDonanteRepository implements PersonaDonanteRepository {
  private final List<PersonaDonante> donantes = new ArrayList<>(); // Simulacion de almacenamiento, para simular validaciones
  private final AtomicLong idGenerator = new AtomicLong(1); // Simulación de identificadores autoincrementales para cada donante.

  @Override
  public List<PersonaDonante> findAll() {
    return new ArrayList<>(donantes);
  }

  @Override
  public Optional<PersonaDonante> findById(Long id) {
    return donantes.stream().filter(d -> d.getId().equals(id)).findFirst();
    // En vez de usar '== id', se puede usar '.equals(id)'.
  }

  @Override
  public Optional<PersonaDonante> findByMedioContacto(String valor) {
    return donantes.stream()
            .filter(donante -> donante.getListaMediosContacto().stream()
                    .anyMatch(medio -> medio.getValor().equalsIgnoreCase(valor))
            )
            .findFirst();
  }

  @Override
  public PersonaDonante save(PersonaDonante donante) {
    if (donante.getId() == null) {
      donante.asignarId(idGenerator.getAndIncrement());
      donantes.add(donante);
    }
    return donante;
    // La condición que se verifica es si tiene ID.
    // Si no tiene, se le asigna y se agrega a la lista.
    // Si tiene, como está en memoria, el objeto se modificó solo.
    // Por lo tanto, no es necesario realizar otra acción, simplemente se devuelve.
  }

  @Override
  public void delete(PersonaDonante donante) {
    donantes.removeIf(c -> c.getId().equals(donante.getId()));
    // En vez de usar '== id', se puede usar '.equals(id)'.
  }
}
