package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.TipoDocumento;

import java.util.List;
import java.util.Optional;

public interface PersonaHumanaRepository {
  List<PersonaHumana> findAll();
  Optional<PersonaHumana> findById(Long id);
  Optional<PersonaHumana> findByDocumento(TipoDocumento tipo, String valor);
  Optional<PersonaHumana> findByMedioContacto(String valor);
  PersonaHumana save(PersonaHumana persona);
  void delete(PersonaHumana persona);
}
