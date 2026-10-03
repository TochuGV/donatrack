package ar.edu.utn.frba.ddsi.frontend.services;


import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.personaJuridica.PersonaJuridicaCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.personaJuridica.PersonaJuridicaResponse;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.personaJuridica.PersonaJuridicaUpdateRequest;
import java.util.List;

public interface PersonaJuridicaService {
  List<PersonaJuridicaResponse> findAll();
  PersonaJuridicaResponse findById(Long id);
  PersonaJuridicaResponse create(PersonaJuridicaCreateRequest request);
  PersonaJuridicaResponse update(Long id, PersonaJuridicaUpdateRequest request);
  void delete(Long id);
}
