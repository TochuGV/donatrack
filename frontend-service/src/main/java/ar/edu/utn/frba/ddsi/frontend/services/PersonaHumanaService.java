package ar.edu.utn.frba.ddsi.frontend.services;

import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.personaHumana.PersonaHumanaCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.personaHumana.PersonaHumanaResponse;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.personaHumana.PersonaHumanaUpdateRequest;
import java.util.List;

public interface PersonaHumanaService {
  List<PersonaHumanaResponse> findAll();
  PersonaHumanaResponse findById(Long id);
  PersonaHumanaResponse create(PersonaHumanaCreateRequest request);
  PersonaHumanaResponse update(Long id, PersonaHumanaUpdateRequest request);
  void delete(Long id);
}