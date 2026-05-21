package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.documento.TipoDocumento;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;

import java.util.List;
import java.util.Optional;

public interface PersonaJuridicaRepository {
  List<PersonaJuridica> findAll();
  Optional<PersonaJuridica> findById(Long id);
  Optional<PersonaJuridica> findByDocumento(TipoDocumento tipo, String valor);
  Optional<PersonaJuridica> findByMedioContacto(String valor);
  PersonaJuridica save(PersonaJuridica persona);
  void delete(PersonaJuridica persona);
}
