package ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services;

import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.common.VinculoUsuarioRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaHumana.PersonaHumanaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaJuridica.PersonaJuridicaCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaJuridica.PersonaJuridicaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaJuridica.PersonaJuridicaUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.common.WebApiCallerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PersonaJuridicaService {
  private final WebApiCallerService webApiCallerService;
  @Value("${donaciones.service.url}/personas-juridicas")
  private String backendUrl;

  public List<PersonaJuridicaResponse> findAll() {
    return webApiCallerService.getList(backendUrl, PersonaJuridicaResponse.class);
  }

  public List<PersonaJuridicaResponse> buscar(String q) {
    if (q != null && !q.isBlank()) {
      String encoded = java.net.URLEncoder.encode(q.trim(), java.nio.charset.StandardCharsets.UTF_8);
      return webApiCallerService.getList(backendUrl + "?q=" + encoded, PersonaJuridicaResponse.class);
    }
    return findAll();
  }

  public PersonaJuridicaResponse findById(Long id) {
    return webApiCallerService.get(backendUrl + "/" + id, PersonaJuridicaResponse.class);
  }

  public PersonaJuridicaResponse create(PersonaJuridicaCreateRequest request) {
    return webApiCallerService.post(backendUrl, request, PersonaJuridicaResponse.class);
  }

  public PersonaJuridicaResponse update(Long id, PersonaJuridicaUpdateRequest request) {
    return webApiCallerService.put(backendUrl + "/" + id, request, PersonaJuridicaResponse.class);
  }

  public PersonaJuridicaResponse updateUserId(Long id, VinculoUsuarioRequest request) {
    return webApiCallerService.patch(backendUrl + "/" + id, request, PersonaJuridicaResponse.class);
  }

  public PersonaJuridicaResponse findByUserId(Long id) {
    return webApiCallerService.get(backendUrl + "/users/" + id, PersonaJuridicaResponse.class);
  }

  public void delete(Long id) {
    webApiCallerService.delete(backendUrl + "/" + id);
  }
}