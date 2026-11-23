package ar.edu.utn.frba.ddsi.frontend.config;

import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.usuario.RolDTO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Objects;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

/**
 * Manejador de autenticación exitosa:
 * 1. Si el usuario intentó acceder a una URL protegida antes de autenticarse,
 *    delega en {@link SavedRequestAwareAuthenticationSuccessHandler} para redirigirlo a ella.
 * 2. Si ingresó directamente al login, lo redirige al dashboard correspondiente según su rol.
 */
@Component
public class RoleBasedAuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

  @Override
  public void onAuthenticationSuccess(
      HttpServletRequest request,
      HttpServletResponse response,
      Authentication authentication) throws IOException {

    clearAuthenticationAttributes(request);
    getRedirectStrategy().sendRedirect(request, response, determineDashboardUrl(authentication));
  }

  private String determineDashboardUrl(Authentication authentication) {
    if (authentication == null || authentication.getAuthorities() == null) {
      return "/";
    }

    String rol = authentication.getAuthorities().stream()
        .map(GrantedAuthority::getAuthority)
        .filter(Objects::nonNull)
        .filter(auth -> auth.startsWith("ROLE_"))
        .findFirst()
        .orElse("");

    if (rol.equals("ROLE_" + RolDTO.DONANTE.name())) {
      return "/donantes/dashboard";
    }
    if (rol.equals("ROLE_" + RolDTO.ENTIDAD_BENEFICIARIA.name())) {
      return "/entidades-beneficiarias/dashboard";
    }
    if (rol.equals("ROLE_" + RolDTO.ADMIN.name())) {
      return "/admin/historial-donaciones";
    }

    return "/";
  }
}
