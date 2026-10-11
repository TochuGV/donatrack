package ar.edu.utn.frba.ddsi.frontend.backend.logistica.services;

import ar.edu.utn.frba.ddsi.common.dto.error.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.common.WebApiCallerService;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.entrega.CambioEstadoEntregaRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.entrega.EntregaResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EntregaService {
  private final WebApiCallerService webApiCallerService;
  @Value("${logistica.service.url}/entregas")
  private String backendUrl;


  
  public List<EntregaResponse> findAll() {
    return webApiCallerService.getList(backendUrl, EntregaResponse.class);
  }


  public EntregaResponse findById(String id) {
    return webApiCallerService.get(backendUrl + "/" + id, EntregaResponse.class);
  }

  public EntregaResponse update(String id, CambioEstadoEntregaRequest request) {
    return webApiCallerService.patch(backendUrl + "/" + id, request, EntregaResponse.class);
  }

  
  public void delete(String id) {
    webApiCallerService.delete(backendUrl + "/" + id);
  }

}