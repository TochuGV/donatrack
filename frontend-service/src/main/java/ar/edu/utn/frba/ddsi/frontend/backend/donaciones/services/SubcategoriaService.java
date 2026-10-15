package ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services;


import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.frontend.common.services.internal.WebApiCallerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SubcategoriaService {
  private final WebApiCallerService webApiCallerService;
  @Value("${donaciones.service.url}/subcategorias")
  private String backendUrl;

  public SubcategoriaResponse findById(Long id) {
    return webApiCallerService.get(backendUrl + "/" + id, SubcategoriaResponse.class);
  }

  public List<SubcategoriaResponse> findAll() {
    return webApiCallerService.getList(backendUrl, SubcategoriaResponse.class);
  }

  public List<SubcategoriaResponse> findAllByCategoriaId(Long categoriaId) {
    UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(backendUrl);
    builder.queryParam("categoriaId", categoriaId);
    String urlFinal = builder.toUriString();
    return webApiCallerService.getList(urlFinal , SubcategoriaResponse.class);
  }
}
