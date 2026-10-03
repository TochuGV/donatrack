package ar.edu.utn.frba.ddsi.frontend.services.impl;


import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.necesidad.NecesidadCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.necesidad.NecesidadUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.services.NecesidadService;
import ar.edu.utn.frba.ddsi.frontend.services.internal.WebApiCallerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NecesidadServiceImpl implements NecesidadService {
  private final WebApiCallerService webApiCallerService;
  @Value("${donaciones.service.url}/necesidades")
  private String backendUrl;

  @Override
  public List<NecesidadResponse> findAll() {
    return webApiCallerService.getList(backendUrl, NecesidadResponse.class);
  }

  @Override
  public NecesidadResponse findById(Long id) {
    return webApiCallerService.get(backendUrl + id, NecesidadResponse.class);
  }

  @Override
  public NecesidadResponse create(NecesidadCreateRequest request) {
    return webApiCallerService.post(backendUrl, request, NecesidadResponse.class);
  }

  @Override
  public NecesidadResponse update(Long id, NecesidadUpdateRequest request) {
    return webApiCallerService.put(backendUrl + id, request, NecesidadResponse.class);
  }

  @Override
  public void delete(Long id) {
    webApiCallerService.delete(backendUrl + id);
  }

}
