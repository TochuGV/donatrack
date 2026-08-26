package ar.edu.utn.frba.ddsi.incentivos.models.repositories;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.TipoDonante;

import java.util.List;
import java.util.Optional;

public interface DonanteRepository {
  List<Donante> findAll();
  Optional<Donante> findById(Long id);
  Optional<Donante> findByTipoDonanteYId(Long id, TipoDonante tipoDonante);
  Donante save(Donante donante);
}
