package ar.edu.utn.frba.ddsi.frontend.services.impl;


import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.personaJuridica.PersonaJuridicaCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.personaJuridica.PersonaJuridicaResponse;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.personaJuridica.PersonaJuridicaUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.services.PersonaJuridicaService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class PersonaJuridicaServiceImpl implements PersonaJuridicaService {

  @Override
  public List<PersonaJuridicaResponse> findAll() {
    return List.of();
  }

  @Override
  public PersonaJuridicaResponse findById(Long id) {
    return null;
  }

  @Override
  public PersonaJuridicaResponse create(PersonaJuridicaCreateRequest request) {
    return null;
  }

  @Override
  public PersonaJuridicaResponse update(Long id, PersonaJuridicaUpdateRequest request) {
    return null;
  }

  @Override
  public void delete(Long id) {

  }
}