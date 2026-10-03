package ar.edu.utn.frba.ddsi.frontend.services.impl;


import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.entidadBeneficiaria.EntidadBeneficiariaCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.entidadBeneficiaria.EntidadBeneficiariaUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.entidadBeneficiaria.NecesidadEntidadResponse;
import ar.edu.utn.frba.ddsi.frontend.services.EntidadBeneficiariaService;
import ar.edu.utn.frba.ddsi.frontend.services.internal.WebApiCallerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.List;


@Service
@RequiredArgsConstructor
public class EntidadBeneficiariaServiceImpl implements EntidadBeneficiariaService {

  private final WebApiCallerService webApiCallerService;
  @Value("${donaciones.service.url}/entidades-beneficiarias")
  private String backendUrl;

  @Override
  public List<EntidadBeneficiariaResponse> findAll() {
    return webApiCallerService.getList(backendUrl, EntidadBeneficiariaResponse.class);
  }

  @Override
  public EntidadBeneficiariaResponse findById(Long id) {
    return webApiCallerService.get(backendUrl + id, EntidadBeneficiariaResponse.class);
  }

  @Override
  public List<NecesidadEntidadResponse> findNecesidadesById(Long id) {
    return webApiCallerService.getList(backendUrl + id + "/necesidades", NecesidadEntidadResponse.class);
  }

  @Override
  public EntidadBeneficiariaResponse create(EntidadBeneficiariaCreateRequest request) {
    return webApiCallerService.post(backendUrl, request, EntidadBeneficiariaResponse.class);
  }

  @Override
  public EntidadBeneficiariaResponse update(Long id, EntidadBeneficiariaUpdateRequest request) {
    return webApiCallerService.put(backendUrl + id, request, EntidadBeneficiariaResponse.class);
  }

  @Override
  public void delete(Long id) {
    webApiCallerService.delete(backendUrl + id);
  }
}
