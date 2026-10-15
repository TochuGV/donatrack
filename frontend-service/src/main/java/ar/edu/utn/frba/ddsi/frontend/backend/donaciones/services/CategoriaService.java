package ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services;

import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion.CategoriaResponse;
import ar.edu.utn.frba.ddsi.frontend.common.services.internal.WebApiCallerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaService{
  @Value("${donaciones.service.url}/categorias")
  private String backendUrl;
  private final WebApiCallerService webApiCallerService;

  public CategoriaResponse findById(Long id) {
    return webApiCallerService.get(backendUrl + "/" + id, CategoriaResponse.class);
  }

  public List<CategoriaResponse> findAll() {
    return webApiCallerService.getList(backendUrl, CategoriaResponse.class);
  }

}
