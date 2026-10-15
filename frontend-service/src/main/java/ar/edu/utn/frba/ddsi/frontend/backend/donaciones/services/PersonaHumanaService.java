package ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services;

import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.common.VinculoUsuarioRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaHumana.PersonaHumanaCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaHumana.PersonaHumanaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaHumana.PersonaHumanaUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.common.services.internal.WebApiCallerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PersonaHumanaService {
  private final WebApiCallerService webApiCallerService;
  @Value("${donaciones.service.url}/personas-humanas")
  private String backendUrl;

  public List<PersonaHumanaResponse> findAll() {
    return webApiCallerService.getList(backendUrl, PersonaHumanaResponse.class);
  }

  public List<PersonaHumanaResponse> buscar(String q) {
    if (q != null && !q.isBlank()) {
      String encoded = java.net.URLEncoder.encode(q.trim(), java.nio.charset.StandardCharsets.UTF_8);
      return webApiCallerService.getList(backendUrl + "?q=" + encoded, PersonaHumanaResponse.class);
    }
    return findAll();
  }

  public PersonaHumanaResponse findById(Long id) {
    return webApiCallerService.get(backendUrl + "/" + id, PersonaHumanaResponse.class);
  }

  public PersonaHumanaResponse create(PersonaHumanaCreateRequest request) {
    return webApiCallerService.post(backendUrl, request, PersonaHumanaResponse.class);
  }

  public PersonaHumanaResponse update(Long id, PersonaHumanaUpdateRequest request) {
    return webApiCallerService.put(backendUrl + "/" + id, request, PersonaHumanaResponse.class);
  }

  public PersonaHumanaResponse updateUserId(Long id, VinculoUsuarioRequest request) {
    return webApiCallerService.patch(backendUrl + "/" + id, request, PersonaHumanaResponse.class);
  }

  public PersonaHumanaResponse findByUserId(Long id) {
    return webApiCallerService.get(backendUrl + "/users/" + id, PersonaHumanaResponse.class);
  }

  public void delete(Long id) {
    webApiCallerService.delete(backendUrl + "/" + id);
  }
}
