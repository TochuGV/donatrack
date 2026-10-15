package ar.edu.utn.frba.ddsi.frontend.common.controllers.advice;

import ar.edu.utn.frba.ddsi.frontend.dto.UsuarioSesionDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalUserAdvice {

  @ModelAttribute("usuario")
  public UsuarioSesionDTO populateUsuario(HttpServletRequest request) {
    if (request == null) {
      return UsuarioSesionDTO.mockPublico();
    }

    String mockRol = request.getParameter("mockRol");
    if (mockRol != null && !mockRol.isBlank()) {
      return switch (mockRol.trim().toUpperCase()) {
        case "ADMIN" -> UsuarioSesionDTO.mockAdmin();
        case "ENTIDAD_BENEFICIARIA", "ENTIDAD" -> UsuarioSesionDTO.mockEntidad();
        case "DONANTE" -> UsuarioSesionDTO.mockDonante();
        case "PUBLICO" -> UsuarioSesionDTO.mockPublico();
        default -> UsuarioSesionDTO.mockDonante();
      };
    }

    HttpSession session = request.getSession(false);
    if (session != null && session.getAttribute("usuario") instanceof UsuarioSesionDTO usuario) {
      return usuario;
    }

    String uri = request.getRequestURI();
    if (uri != null) {
      if (uri.startsWith("/admin") || uri.startsWith("/views/admin")) {
        return UsuarioSesionDTO.mockAdmin();
      }
      if (uri.startsWith("/entidades-beneficiarias") || uri.startsWith("/views/entidad")) {
        return UsuarioSesionDTO.mockEntidad();
      }
      if (uri.startsWith("/donantes") || uri.startsWith("/views/donante")) {
        return UsuarioSesionDTO.mockDonante();
      }
    }

    return UsuarioSesionDTO.mockPublico();
  }
}
