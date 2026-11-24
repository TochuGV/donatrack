package ar.edu.utn.frba.ddsi.frontend.web.shared;

import ar.edu.utn.frba.ddsi.common.dto.pageable.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.EntidadBeneficiariaService;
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

@Controller
@RequiredArgsConstructor
@Slf4j
public class NotificacionController {

  private static final int DEFAULT_SIZE_NOTIFICACIONES = 10;

  private final NotificacionService notificacionService;
  private final EntidadBeneficiariaService entidadBeneficiariaService;

  public record DestinatarioInfo(String tipoDestinatario, Long id) {}

  @GetMapping({"/notificaciones", "/donantes/notificaciones", "/entidades-beneficiarias/notificaciones", "/admin/notificaciones"})
  public String mostrarNotificaciones(
      @SessionAttribute(value = "userId", required = false) Long userId,
      @RequestParam(required = false) String estado,
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "10") Integer size,
      HttpSession session,
      Model model) {

    DestinatarioInfo destinatario = resolverDestinatario(userId, session);
    cargarNotificacionesEnModelo(destinatario, estado, page, size, session, model);
    ajustarUsuarioParaHeader(model, destinatario);
    cargarRetornoSegunRol(model, destinatario);

    return "notificaciones";
  }

  @GetMapping("/notificaciones/fragmento-tabla")
  public String paginarTabla(
      @SessionAttribute(value = "userId", required = false) Long userId,
      @RequestParam(required = false) String estado,
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "10") Integer size,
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

    boolean tieneNoLeidas = false;
    try {
      DestinatarioInfo destinatario = resolverDestinatario(userId, session);
      PageResponse<NotificacionResponse> noLeidas = notificacionService
          .findAllByDestinatario(destinatario.tipoDestinatario(), destinatario.id(), "ENVIADA", 0, 1);

      long cantidadNoLeidas = noLeidas.totalElements();
      tieneNoLeidas = cantidadNoLeidas > 0;
    } catch (RuntimeException e) {
      log.warn("No se pudo actualizar el badge de notificaciones | mensaje={}", e.getMessage());
      if (session != null && Boolean.TRUE.equals(session.getAttribute("tieneNotificacionesNoLeidas"))) {
        tieneNoLeidas = true;
      }
    }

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
      @RequestParam(defaultValue = "10") Integer size,
      HttpServletRequest request,
      HttpSession session,
      Model model) {

    try {
      this.notificacionService.marcarComoLeida(id);
    } catch (Exception e) {
      log.error("Error marcando notificación como leída | notificacionId={} mensaje={}", id, e.getMessage(), e);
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
      Integer page,
      Integer size,
      HttpSession session,
      Model model) {

    int paginaEfectiva = page != null ? Math.max(0, page) : 0;
    int tamanoEfectivo = (size != null && size > 0 && size <= 100) ? size : DEFAULT_SIZE_NOTIFICACIONES;
    String estadoNormalizado = (estado != null && !estado.isBlank()) ? estado.trim() : null;

    try {
      PageResponse<NotificacionResponse> notificaciones = notificacionService
          .findAllByDestinatario(destinatario.tipoDestinatario(), destinatario.id(), estadoNormalizado, paginaEfectiva, tamanoEfectivo);

      if (paginaEfectiva > 0 && notificaciones.content().isEmpty() && notificaciones.totalElements() > 0) {
        paginaEfectiva = Math.max(0, notificaciones.totalPages() - 1);
        notificaciones = notificacionService
            .findAllByDestinatario(destinatario.tipoDestinatario(), destinatario.id(), estadoNormalizado, paginaEfectiva, tamanoEfectivo);
      }

      PageResponse<NotificacionResponse> noLeidas = notificacionService
          .findAllByDestinatario(destinatario.tipoDestinatario(), destinatario.id(), "ENVIADA", 0, 1);

      long cantidadNoLeidas = noLeidas.totalElements();
      boolean tieneNoLeidas = cantidadNoLeidas > 0;

      if (session != null) {
        session.setAttribute("tieneNotificacionesNoLeidas", tieneNoLeidas);
      }
      model.addAttribute("notificacionesDisponibles", true);
      model.addAttribute("tieneNotificacionesNoLeidas", tieneNoLeidas);
      model.addAttribute("cantidadNoLeidas", cantidadNoLeidas);

      model.addAttribute("notificaciones", notificaciones.content()); //ESTOS METODOS DE TOTAL PAGES Y CONTENT VIENEN DE PAGINATION DE SPRING
      model.addAttribute("currentPage", paginaEfectiva);
      model.addAttribute("totalPages", notificaciones.totalPages());
      model.addAttribute("size", tamanoEfectivo);
      model.addAttribute("totalNotificaciones", notificaciones.totalElements());
      model.addAttribute("estadoSeleccionado", estadoNormalizado != null ? estadoNormalizado : "");
    } catch (RuntimeException e) {
      log.warn("Sección de notificaciones no disponible | tipoDestinatario={} id={} mensaje={}",
          destinatario.tipoDestinatario(), destinatario.id(), e.getMessage());
      model.addAttribute("notificacionesDisponibles", false);
      model.addAttribute("notificaciones", java.util.List.of());
      model.addAttribute("currentPage", paginaEfectiva);
      model.addAttribute("totalPages", 1);
      model.addAttribute("size", tamanoEfectivo);
      model.addAttribute("totalNotificaciones", 0L);
      model.addAttribute("cantidadNoLeidas", 0L);
      model.addAttribute("estadoSeleccionado", estadoNormalizado != null ? estadoNormalizado : "");
    }
  }

  private void cargarRetornoSegunRol(Model model, DestinatarioInfo destinatario) {
    if ("ADMINISTRADOR".equals(destinatario.tipoDestinatario())) {
      model.addAttribute("volverUrl", "/admin/historial-donaciones");
      model.addAttribute("volverTexto", "Volver a Donaciones");
    } else if ("ENTIDAD_BENEFICIARIA".equals(destinatario.tipoDestinatario())) {
      model.addAttribute("volverUrl", "/entidades-beneficiarias/dashboard");
      model.addAttribute("volverTexto", "Volver a Donaciones Recibidas");
    } else {
      model.addAttribute("volverUrl", "/donantes/dashboard");
      model.addAttribute("volverTexto", "Volver a Mis Donaciones");
    }
  }

  private DestinatarioInfo resolverDestinatario(Long userId, HttpSession session) {
    Object rolObj = session != null ? session.getAttribute("rol") : null;
    String rol = rolObj != null ? rolObj.toString() : "";

    if (userId != null && session != null) {
      // 1. Probar perfil de donante desde sesión
      Object donanteIdObj = session.getAttribute("donanteId");
      Object tipoDonanteObj = session.getAttribute("tipoDonante");
      if (donanteIdObj instanceof Long donanteId && tipoDonanteObj != null) {
        String tipo = "JURIDICA".equalsIgnoreCase(tipoDonanteObj.toString())
            ? "DONANTE_JURIDICO"
            : "DONANTE_HUMANO";
        return new DestinatarioInfo(tipo, donanteId);
      }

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
