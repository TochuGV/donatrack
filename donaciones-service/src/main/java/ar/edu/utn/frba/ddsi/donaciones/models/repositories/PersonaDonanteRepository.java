package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;

import java.util.List;
import java.util.Optional;

public interface PersonaDonanteRepository {
  List<PersonaDonante> findAll();
  Optional<PersonaDonante> findById(Long id);
  Optional<PersonaDonante> findByMedioContacto(String valor);
  PersonaDonante save (PersonaDonante donante);
  void delete (PersonaDonante donante);
}