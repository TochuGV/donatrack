package ar.edu.utn.frba.ddsi.frontend.services.impl;

import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion.CategoriaResponse;
import ar.edu.utn.frba.ddsi.frontend.services.CategoriaService;
import ar.edu.utn.frba.ddsi.frontend.services.internal.WebApiCallerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaServiceImpl implements CategoriaService {
  @Value("${donaciones.service.url}/categorias")
  private String backendUrl;
  private final WebApiCallerService webApiCallerService;

  @Override
  public CategoriaResponse findById(Long id) {
    return webApiCallerService.get(backendUrl + id, CategoriaResponse.class);
  }

  @Override
  public List<CategoriaResponse> findAll() {
    return webApiCallerService.getList(backendUrl + "/categorias", CategoriaResponse.class);
  }

}
