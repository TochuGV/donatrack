package ar.edu.utn.frba.ddsi.frontend.backend.notificaciones.services;

import ar.edu.utn.frba.ddsi.frontend.common.services.internal.WebApiCallerService;
import ar.edu.utn.frba.ddsi.frontend.backend.notificaciones.dto.NotificacionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificacionService {
  private final WebApiCallerService webApiCallerService;
  @Value("${notificaciones.service.url}/notificaciones")
  private String backendUrl;

  public List<NotificacionResponse> findAll() {
    return webApiCallerService.getList(backendUrl, NotificacionResponse.class);
  }
  
  public NotificacionResponse findById(Long id) {
    return webApiCallerService.get(backendUrl + "/" + id, NotificacionResponse.class);
  }
  
  public void delete(Long id) {
    webApiCallerService.delete(backendUrl + "/" + id);
  }

}
