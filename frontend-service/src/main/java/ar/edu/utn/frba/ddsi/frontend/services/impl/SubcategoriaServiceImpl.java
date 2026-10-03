package ar.edu.utn.frba.ddsi.frontend.services.impl;


import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.frontend.services.SubcategoriaService;
import ar.edu.utn.frba.ddsi.frontend.services.internal.WebApiCallerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SubcategoriaServiceImpl implements SubcategoriaService {
  private final WebApiCallerService webApiCallerService;
  @Value("${donaciones.service.url}/subcategorias")
  private String backendUrl;

  @Override
  public SubcategoriaResponse findById(Long id) {
    return webApiCallerService.get(backendUrl + "/" + id, SubcategoriaResponse.class);
  }

  @Override
  public List<SubcategoriaResponse> findAllByCategoriaId(Long categoriaId) {
    UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(backendUrl);
    builder.queryParam("categoriaId", categoriaId);
    String urlFinal = builder.toUriString();
    return webApiCallerService.getList(urlFinal , SubcategoriaResponse.class);
  }

}
