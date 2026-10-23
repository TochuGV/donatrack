package ar.edu.utn.frba.ddsi.frontend.web.shared;

import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaHumana.PersonaHumanaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaJuridica.PersonaJuridicaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.EntidadBeneficiariaService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.PersonaHumanaService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.PersonaJuridicaService;
import ar.edu.utn.frba.ddsi.frontend.clients.notificaciones.dto.NotificacionResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.notificaciones.services.NotificacionService;
import ar.edu.utn.frba.ddsi.frontend.dto.UsuarioSesionDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
@Slf4j
public class NotificacionController {

  private final NotificacionService notificacionService;
  private final PersonaHumanaService personaHumanaService;
  private final PersonaJuridicaService personaJuridicaService;
  private final EntidadBeneficiariaService entidadBeneficiariaService;

  public record DestinatarioInfo(String tipoDestinatario, Long id) {}

  @GetMapping({"/notificaciones", "/donantes/notificaciones", "/entidades-beneficiarias/notificaciones", "/admin/notificaciones"})
  public String mostrarNotificaciones(
      @SessionAttribute(value = "userId", required = false) Long userId,
      @RequestParam(required = false) String estado,
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "5") Integer size,
      HttpSession session,
      Model model) {

    DestinatarioInfo destinatario = resolverDestinatario(userId, session);
    cargarNotificacionesEnModelo(destinatario, estado, page, size, session, model);
    ajustarUsuarioParaHeader(model, destinatario);

    return "notificaciones";
  }

  @GetMapping("/notificaciones/fragmento-tabla")
  public String paginarTabla(
      @SessionAttribute(value = "userId", required = false) Long userId,
      @RequestParam(required = false) String estado,
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "5") Integer size,
      HttpSession session,
      Model model) {

    DestinatarioInfo destinatario = resolverDestinatario(userId, session);
    cargarNotificacionesEnModelo(destinatario, estado, page, size, session, model);

    return "notificaciones :: tabla-notificaciones";
  }

  @GetMapping("/notificaciones/badge")
  public String obtenerBadge(
      @SessionAttribute(value = "userId", required = false) Long userId,
      HttpSession session,
      Model model) {

    DestinatarioInfo destinatario = resolverDestinatario(userId, session);
    List<NotificacionResponse> todas = notificacionService.findAllByDestinatario(
        destinatario.tipoDestinatario(), destinatario.id());

    boolean tieneNoLeidas = todas != null && todas.stream().anyMatch(NotificacionResponse::isEnviada);
    if (session != null) {
      session.setAttribute("tieneNotificacionesNoLeidas", tieneNoLeidas);
    }
    model.addAttribute("tieneNotificacionesNoLeidas", tieneNoLeidas);

    return "notificaciones :: notification-badge";
  }

  @RequestMapping(value = "/notificaciones/{id}/marcar-leida", method = {RequestMethod.POST, RequestMethod.PATCH})
  public String marcarComoLeida(
      @PathVariable Long id,
      @SessionAttribute(value = "userId", required = false) Long userId,
      @RequestParam(required = false) String estado,
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "5") Integer size,
      HttpServletRequest request,
      HttpSession session,
      Model model) {

    try {
      this.notificacionService.marcarComoLeida(id);
    } catch (Exception e) {
      log.error("No se pudo marcar la notificación con ID {} como leída: {}", id, e.getMessage());
      model.addAttribute("errorNotificaciones", "No se pudo actualizar el estado de la notificación.");
    }

    DestinatarioInfo destinatario = resolverDestinatario(userId, session);
    cargarNotificacionesEnModelo(destinatario, estado, page, size, session, model);

    if (request != null && "true".equalsIgnoreCase(request.getHeader("HX-Request"))) {
      return "notificaciones :: tabla-notificaciones";
    }

    return "redirect:/notificaciones";
  }

  private void cargarNotificacionesEnModelo(
      DestinatarioInfo destinatario,
      String estado,
      int page,
      int size,
      HttpSession session,
      Model model) {

    List<NotificacionResponse> todas = notificacionService.findAllByDestinatario(
        destinatario.tipoDestinatario(), destinatario.id());

    long cantidadNoLeidas = todas.stream().filter(NotificacionResponse::isEnviada).count();
    boolean tieneNoLeidas = cantidadNoLeidas > 0;
    if (session != null) {
      session.setAttribute("tieneNotificacionesNoLeidas", tieneNoLeidas);
    }
    model.addAttribute("tieneNotificacionesNoLeidas", tieneNoLeidas);
    model.addAttribute("cantidadNoLeidas", cantidadNoLeidas);

    // Filtrar según el estado: "ENVIADA", "LEIDA", o todas si vacío/null
    List<NotificacionResponse> filtradas;
    if (estado != null && !estado.isBlank()) {
      filtradas = todas.stream()
          .filter(n -> estado.equalsIgnoreCase(n.getEstadoActual()))
          .toList();
    } else {
      filtradas = todas;
    }

    int totalElementos = filtradas.size();
    int totalPages = calcularTotalPaginas(totalElementos, size);
    int validPage = Math.max(0, totalPages > 0 ? Math.min(page, totalPages - 1) : 0);
    List<NotificacionResponse> paginadas = paginarLista(filtradas, validPage, size);

    model.addAttribute("notificaciones", paginadas);
    model.addAttribute("currentPage", validPage);
    model.addAttribute("totalPages", totalPages);
    model.addAttribute("size", size);
    model.addAttribute("totalNotificaciones", totalElementos);
    model.addAttribute("estadoSeleccionado", estado != null ? estado : "");
  }

  private <T> List<T> paginarLista(List<T> lista, int page, int size) {
    int total = lista.size();
    int fromIndex = page * size;
    if (fromIndex >= total) {
      return List.of();
    }
    int toIndex = Math.min(fromIndex + size, total);
    return lista.subList(fromIndex, toIndex);
  }

  private int calcularTotalPaginas(int totalElementos, int size) {
    if (totalElementos == 0) return 0;
    return (int) Math.ceil((double) totalElementos / size);
  }

  private DestinatarioInfo resolverDestinatario(Long userId, HttpSession session) {
    Object rolObj = session != null ? session.getAttribute("rol") : null;
    String rol = rolObj != null ? rolObj.toString() : "";

    if (userId != null) {
      // 1. Probar perfil de donante
      try {
        Map<Long, String> parIdTipo = this.obtenerIdDonante(userId);
        Map.Entry<Long, String> entry = parIdTipo.entrySet().iterator().next();
        String tipo = "PERSONA_HUMANA".equals(entry.getValue()) ? "DONANTE_HUMANO" : "DONANTE_JURIDICO";
        return new DestinatarioInfo(tipo, entry.getKey());
      } catch (Exception ignored) {}

      // 2. Probar perfil de entidad beneficiaria
      try {
        EntidadBeneficiariaResponse entidad = this.entidadBeneficiariaService.findByUserId(userId);
        if (entidad != null) {
          return new DestinatarioInfo("ENTIDAD_BENEFICIARIA", entidad.id());
        }
      } catch (Exception ignored) {}

      // 3. Administrador
      if (rol.contains("ADMIN")) {
        return new DestinatarioInfo("ADMINISTRADOR", userId);
      }
    }

    // Fallbacks para navegación en desarrollo/mock
    if (rol.contains("ADMIN")) {
      return new DestinatarioInfo("ADMINISTRADOR", userId != null ? userId : 2L);
    }
    if (rol.contains("ENTIDAD")) {
      return new DestinatarioInfo("ENTIDAD_BENEFICIARIA", userId != null ? userId : 3L);
    }

    return new DestinatarioInfo("DONANTE_HUMANO", userId != null ? userId : 1L);
  }

  private Map<Long, String> obtenerIdDonante(Long userId) {
    try {
      PersonaHumanaResponse personaHumana = this.personaHumanaService.findByUserId(userId);
      if (personaHumana != null) {
        return Map.of(personaHumana.id(), "PERSONA_HUMANA");
      }
    } catch (Exception ignored) {}

    try {
      PersonaJuridicaResponse personaJuridica = this.personaJuridicaService.findByUserId(userId);
      if (personaJuridica != null) {
        return Map.of(personaJuridica.id(), "PERSONA_JURIDICA");
      }
    } catch (Exception ignored) {}

    throw new IllegalStateException("El usuario " + userId + " no tiene un perfil de donante asociado.");
  }

  private void ajustarUsuarioParaHeader(Model model, DestinatarioInfo destinatario) {
    Object usuarioAttr = model.getAttribute("usuario");
    if (usuarioAttr instanceof UsuarioSesionDTO usuario && (!usuario.isAutenticado() || "PUBLICO".equals(usuario.rol()))) {
      if ("ADMINISTRADOR".equals(destinatario.tipoDestinatario())) {
        model.addAttribute("usuario", UsuarioSesionDTO.mockAdmin());
      } else if ("ENTIDAD_BENEFICIARIA".equals(destinatario.tipoDestinatario())) {
        model.addAttribute("usuario", UsuarioSesionDTO.mockEntidad());
      } else {
        model.addAttribute("usuario", UsuarioSesionDTO.mockDonante());
      }
    }
  }
}
