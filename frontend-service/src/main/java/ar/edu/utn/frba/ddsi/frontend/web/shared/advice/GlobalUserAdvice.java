package ar.edu.utn.frba.ddsi.frontend.web.shared.advice;

import ar.edu.utn.frba.ddsi.frontend.dto.UsuarioSesionDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalUserAdvice {

  @ModelAttribute("usuario")
  public UsuarioSesionDTO populateUsuario(HttpServletRequest request, Authentication authentication) {
    Authentication auth = authentication != null
        ? authentication
        : SecurityContextHolder.getContext().getAuthentication();

    if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
      return null;
    }

    if (request == null) {
      return null;
    }

    HttpSession session = request.getSession(false);
    if (session != null && session.getAttribute("usuario") instanceof UsuarioSesionDTO usuario) {
      return usuario;
    }

    // Fallback anormal que construye el usuario con info de la autenticacion
    String rol = null;
    if (session != null && session.getAttribute("rol") != null) {
      rol = session.getAttribute("rol").toString();
    } else if (auth.getAuthorities() != null && !auth.getAuthorities().isEmpty()) {
      rol = auth.getAuthorities().stream()
          .map(a -> a.getAuthority())
          .filter(a -> a.startsWith("ROLE_"))
          .map(a -> a.substring(5))
          .findFirst()
          .orElse(null);
    }

    Long userId = session != null && session.getAttribute("userId") instanceof Long id
        ? id
        : null;

    Long donanteId = session != null && session.getAttribute("donanteId") instanceof Long dId
        ? dId
        : null;

    String tipoDonante = session != null && session.getAttribute("tipoDonante") instanceof String tDonante
        ? tDonante
        : null;

    UsuarioSesionDTO usuarioFallback = UsuarioSesionDTO.builder()
        .id(userId)
        .username(auth.getName())
        .nombreCompleto(auth.getName())
        .rol(rol)
        .donanteId(donanteId)
        .tipoDonante(tipoDonante)
        .cantidadNotificaciones(0)
        .autenticado(true)
        .build();

    if (session != null) {
      session.setAttribute("usuario", usuarioFallback);
    }

    return usuarioFallback;
  }
}
