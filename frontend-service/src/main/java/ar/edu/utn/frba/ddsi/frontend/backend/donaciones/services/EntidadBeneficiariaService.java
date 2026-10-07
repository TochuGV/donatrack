package ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services;


import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.entidadBeneficiaria.NecesidadEntidadResponse;
import ar.edu.utn.frba.ddsi.frontend.common.WebApiCallerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.List;
import org.springframework.web.util.UriComponentsBuilder;


@Service
@RequiredArgsConstructor
public class EntidadBeneficiariaService {
  private final WebApiCallerService webApiCallerService;
  @Value("${donaciones.service.url}/entidades-beneficiarias")
  private String backendUrl;

  public List<EntidadBeneficiariaResponse> findAll(String razonSocial) {
    String url = UriComponentsBuilder.fromUriString(backendUrl).queryParam("razonSocial", razonSocial).build().toUriString();
    return webApiCallerService.getList(url, EntidadBeneficiariaResponse.class);
  }

  public EntidadBeneficiariaResponse findById(Long id) {
    return webApiCallerService.get(backendUrl + "/" + id, EntidadBeneficiariaResponse.class);
  }

  public List<NecesidadEntidadResponse> findNecesidadesById(Long id) {
    return webApiCallerService.getList(backendUrl + "/" + id + "/necesidades", NecesidadEntidadResponse.class);
  }

  public EntidadBeneficiariaResponse create(EntidadBeneficiariaCreateRequest request) {
    return webApiCallerService.post(backendUrl, request, EntidadBeneficiariaResponse.class);
  }

  public EntidadBeneficiariaResponse update(Long id, EntidadBeneficiariaUpdateRequest request) {
    return webApiCallerService.put(backendUrl + "/" + id, request, EntidadBeneficiariaResponse.class);
  }

  public void delete(Long id) {
    webApiCallerService.delete(backendUrl + "/" + id);
  }
}
