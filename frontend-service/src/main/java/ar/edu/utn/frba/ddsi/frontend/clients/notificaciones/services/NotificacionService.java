package ar.edu.utn.frba.ddsi.frontend.clients.notificaciones.services;

import ar.edu.utn.frba.ddsi.frontend.clients.WebApiCallerService;
import ar.edu.utn.frba.ddsi.frontend.clients.notificaciones.dto.NotificacionResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.notificaciones.dto.NotificacionUpdateRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificacionService {
  private final WebApiCallerService webApiCallerService;
  @Value("${notificaciones.service.url}/notificaciones")
  private String backendUrl;

  public List<NotificacionResponse> findAll() {
    return webApiCallerService.getList(backendUrl, NotificacionResponse.class);
  }

  public List<NotificacionResponse> findAllByDestinatario(String tipoDestinatario, Long id) {
    try {
      String url = backendUrl + "?tipoDestinatario=" + tipoDestinatario + "&id=" + id;
      return webApiCallerService.getList(url, NotificacionResponse.class);
    } catch (Exception e) {
      log.warn("Error al consultar notificaciones para tipoDestinatario={} y id={}: {}", tipoDestinatario, id, e.getMessage());
      return List.of();
    }
  }

  public NotificacionResponse findById(Long id) {
    return webApiCallerService.get(backendUrl + "/" + id, NotificacionResponse.class);
  }

  public NotificacionResponse marcarComoLeida(Long id) {
    String url = backendUrl + "/" + id;
    return webApiCallerService.patch(url, new NotificacionUpdateRequest("LEIDA"), NotificacionResponse.class);
  }

  public void delete(Long id) {
    webApiCallerService.delete(backendUrl + "/" + id);
  }
}
