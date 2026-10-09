package ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services;


import ar.edu.utn.frba.ddsi.common.dto.error.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.entidadBeneficiaria.NecesidadEntidadResponse;
import ar.edu.utn.frba.ddsi.frontend.common.WebApiCallerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import java.util.List;
import org.springframework.web.util.UriComponentsBuilder;
import java.util.ArrayList;


@Service
@RequiredArgsConstructor
public class EntidadBeneficiariaService {
  private final WebApiCallerService webApiCallerService;
  @Value("${donaciones.service.url}/entidades-beneficiarias")
  private String backendUrl;

  public PageResponse<EntidadBeneficiariaResponse> findAll(String razonSocial, int page, int size) {
    UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(backendUrl)
        .queryParam("page", page)
        .queryParam("size", size);

    if (razonSocial != null && !razonSocial.isBlank()) {
      builder.queryParam("razonSocial", razonSocial);
    }

    String url = builder.build().toUriString();

    return webApiCallerService.get(url, new ParameterizedTypeReference<>() {});
  }

  public List<EntidadBeneficiariaResponse> findAll() {
    List<EntidadBeneficiariaResponse> entidades = new ArrayList<>();
    int page = 0;
    int totalPages;
    do {
      String url = UriComponentsBuilder.fromUriString(backendUrl)
          .queryParam("page", page)
          .queryParam("size", 100)
          .build()
          .toUriString();
      PageResponse<EntidadBeneficiariaResponse> respuesta = webApiCallerService.get(
          url, new ParameterizedTypeReference<>() {});
      if (respuesta == null || respuesta.content() == null) return entidades;
      entidades.addAll(respuesta.content());
      totalPages = respuesta.totalPages();
      page++;
    } while (page < totalPages);
    return entidades;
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
