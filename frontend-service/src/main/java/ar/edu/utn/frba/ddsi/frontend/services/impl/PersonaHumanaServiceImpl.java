package ar.edu.utn.frba.ddsi.frontend.services.impl;

import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.personaHumana.PersonaHumanaCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.personaHumana.PersonaHumanaResponse;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.personaHumana.PersonaHumanaUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.services.PersonaHumanaService;
import ar.edu.utn.frba.ddsi.frontend.services.internal.WebApiCallerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PersonaHumanaServiceImpl implements PersonaHumanaService {
  private final WebApiCallerService webApiCallerService;
  @Value("${donaciones.service.url}/personas-humanas")
  private String backendUrl;

  @Override
  public List<PersonaHumanaResponse> findAll() {
    return webApiCallerService.getList(backendUrl, PersonaHumanaResponse.class);
  }

  @Override
  public PersonaHumanaResponse findById(Long id) {
    return webApiCallerService.get(backendUrl + id, PersonaHumanaResponse.class);
  }

  @Override
  public PersonaHumanaResponse create(PersonaHumanaCreateRequest request) {
    return webApiCallerService.post(backendUrl, request, PersonaHumanaResponse.class);
  }

  @Override
  public PersonaHumanaResponse update(Long id, PersonaHumanaUpdateRequest request) {
    return webApiCallerService.put(backendUrl + id, request, PersonaHumanaResponse.class);
  }

  @Override
  public void delete(Long id) {
    webApiCallerService.delete(backendUrl + id);
  }
}
