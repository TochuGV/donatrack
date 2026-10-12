package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaHumana.PersonaHumanaUpdateRequest;

import java.util.List;

public interface PersonaHumanaService {
  List<PersonaHumanaResponse> findAll();
  List<PersonaHumanaResponse> buscar(String q);
  PersonaHumanaResponse findById(Long id);
  PersonaHumanaResponse create(PersonaHumanaCreateRequest request);
  PersonaHumanaResponse update(Long id, PersonaHumanaUpdateRequest request);
  PersonaHumanaResponse procesarDonanteImportado(PersonaHumanaCreateRequest request);
  void delete(Long id);
}