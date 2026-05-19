package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.TipoDocumento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;

import java.util.List;
import java.util.Optional;
// TODO: Cambiar la ubicación de 'Documento' y 'TipoDocumento'
public interface PersonaJuridicaRepository {
  List<PersonaJuridica> findAll();
  Optional<PersonaJuridica> findById(Long id);
  Optional<PersonaJuridica> findByDocumento(TipoDocumento tipo, String valor);
  Optional<PersonaJuridica> findByMedioContacto(String valor);
  PersonaJuridica save(PersonaJuridica persona);
  void delete(PersonaJuridica persona);
}
