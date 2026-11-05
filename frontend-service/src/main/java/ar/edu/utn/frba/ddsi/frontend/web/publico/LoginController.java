package ar.edu.utn.frba.ddsi.frontend.web.publico;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.WebAttributes;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class LoginController {
  @GetMapping("/login")
  public String login(
      @RequestParam(name = "error", required = false) String error,
      @RequestParam(name = "logout", required = false) String logout,
      @RequestParam(name = "unauthorized", required = false) String unauthorized,
      @RequestParam(name = "cuentaActualizada", required = false) String cuentaActualizada, // TODO: Buscar otro nombre!
      HttpServletRequest request,
      Model model) {

    // Según el tipo de error, se muestra un mensaje de error o éxito en la vista de login
    if (error != null) {
      HttpSession session = request.getSession(false);
      if (session != null) {
        AuthenticationException authEx = (AuthenticationException) session.getAttribute(WebAttributes.AUTHENTICATION_EXCEPTION);
        if (authEx instanceof AuthenticationServiceException) {
          model.addAttribute("mensajeError", "El servicio de autenticación no se encuentra disponible temporalmente. Intente nuevamente en unos minutos.");
        } else {
          model.addAttribute("mensajeError", "Credenciales inválidas. Por favor verifique su usuario y contraseña.");
        }
      } else {
        model.addAttribute("mensajeError", "Credenciales inválidas. Por favor verifique su usuario y contraseña.");
      }
    } else if (unauthorized != null) {
      model.addAttribute("mensajeError", "Su sesión ha expirado o no cuenta con los permisos necesarios. Inicie sesión nuevamente.");
    } else if (logout != null) {
      model.addAttribute("mensajeExito", "Ha cerrado sesión de forma exitosa.");
    } else if (cuentaActualizada != null) {
      model.addAttribute("mensajeExito", "Se actualizaron tus credenciales de acceso! Iniciá sesión nuevamente.");
    }

    return "login";
  }
}
