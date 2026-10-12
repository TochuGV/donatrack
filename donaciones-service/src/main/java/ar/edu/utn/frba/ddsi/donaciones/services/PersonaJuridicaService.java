package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaCreateRequest;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaJuridica.PersonaJuridicaUpdateRequest;

import java.util.List;

public interface PersonaJuridicaService {
  List<PersonaJuridicaResponse> findAll();
  List<PersonaJuridicaResponse> buscar(String q);
  PersonaJuridicaResponse findById(Long id);
  PersonaJuridicaResponse create(PersonaJuridicaCreateRequest request);
  PersonaJuridicaResponse update(Long id, PersonaJuridicaUpdateRequest request);
  PersonaJuridicaResponse procesarDonanteImportado(PersonaJuridicaCreateRequest juridicaCreateDTO);
  void delete(Long id);
}
