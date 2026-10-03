package ar.edu.utn.frba.ddsi.frontend.services.impl;


import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.necesidad.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.ddsi.frontend.services.internal.WebApiCallerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.List;


@Service
@RequiredArgsConstructor
public class EntidadBeneficiariaServiceImpl {

  private final WebApiCallerService webApiCallerService;
  @Value("${donaciones.service.url}")
  private String backendUrl;

  public List<EntidadBeneficiariaDTO> obtenerTodas() {
    return webApiCallerService.getList(backendUrl + "/entidades-beneficiarias", EntidadBeneficiariaDTO.class);
  }

  public EntidadBeneficiariaDTO obtenerPorId(Long id) {
    return webApiCallerService.get(backendUrl + "/entidades-beneficiarias/" + id, EntidadBeneficiariaDTO.class);
  }

  public EntidadBeneficiariaDTO crear(EntidadBeneficiariaDTO dto) {
    return webApiCallerService.post(backendUrl + "/entidades-beneficiarias", dto, EntidadBeneficiariaDTO.class);
  }

  public EntidadBeneficiariaDTO actualizar(Long id, EntidadBeneficiariaDTO dto) {
    return webApiCallerService.put(backendUrl + "/entidades-beneficiarias/" + id, dto, EntidadBeneficiariaDTO.class);
  }

  public void eliminar(Long id) {
    webApiCallerService.delete(backendUrl + "/entidades-beneficiarias/" + id);
  }

}
