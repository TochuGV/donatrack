package ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services;


import ar.edu.utn.frba.ddsi.common.dto.error.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.entidadBeneficiaria.NecesidadEntidadResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.frontend.common.WebApiCallerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import java.util.List;
import org.springframework.web.util.UriComponentsBuilder;


@Service
@RequiredArgsConstructor
public class EntidadBeneficiariaService {
  private final WebApiCallerService webApiCallerService;
  @Value("${donaciones.service.url}/entidades-beneficiarias")
  private String backendUrl;

  public PageResponse<EntidadBeneficiariaResponse> findAll(String razonSocial, Integer page, Integer size) {
    UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(backendUrl)
        .queryParam("page", page)
        .queryParam("size", size);

    if (razonSocial != null && !razonSocial.isBlank()) {
      builder.queryParam("razonSocial", razonSocial);
    }

    String url = builder.build().toUriString();
    return webApiCallerService.getPage(url, new ParameterizedTypeReference<PageResponse<EntidadBeneficiariaResponse>>() {});
  }

  public PageResponse<NecesidadResponse> findNecesidadesById(Long id, Integer page, Integer size) {
    String url = UriComponentsBuilder.fromUriString(backendUrl + "/" + id + "/necesidades")
        .queryParam("page", page)
        .queryParam("size", size)
        .build().toUriString();;

    return webApiCallerService.getPage(url, new ParameterizedTypeReference<PageResponse<NecesidadResponse>>() {});
    //return webApiCallerService.getList(backendUrl + "/" + id + "/necesidades", NecesidadEntidadResponse.class);
  }

  public EntidadBeneficiariaResponse findById(Long id) {
    return webApiCallerService.get(backendUrl + "/" + id, EntidadBeneficiariaResponse.class);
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
