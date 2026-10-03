package ar.edu.utn.frba.ddsi.frontend.services.impl;

import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.personaJuridica.PersonaJuridicaCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.personaJuridica.PersonaJuridicaResponse;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.personaJuridica.PersonaJuridicaUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.services.PersonaJuridicaService;
import ar.edu.utn.frba.ddsi.frontend.services.internal.WebApiCallerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PersonaJuridicaServiceImpl implements PersonaJuridicaService {
  private final WebApiCallerService webApiCallerService;
  @Value("${donaciones.service.url}/personas-juridicas")
  private String backendUrl;

  @Override
  public List<PersonaJuridicaResponse> findAll() {
    return webApiCallerService.getList(backendUrl, PersonaJuridicaResponse.class);
  }

  @Override
  public PersonaJuridicaResponse findById(Long id) {
    return webApiCallerService.get(backendUrl + id, PersonaJuridicaResponse.class);
  }

  @Override
  public PersonaJuridicaResponse create(PersonaJuridicaCreateRequest request) {
    return webApiCallerService.post(backendUrl, request, PersonaJuridicaResponse.class);
  }

  @Override
  public PersonaJuridicaResponse update(Long id, PersonaJuridicaUpdateRequest request) {
    return webApiCallerService.put(backendUrl + id, request, PersonaJuridicaResponse.class);
  }

  @Override
  public void delete(Long id) {
    webApiCallerService.delete(backendUrl + id);

  }
}