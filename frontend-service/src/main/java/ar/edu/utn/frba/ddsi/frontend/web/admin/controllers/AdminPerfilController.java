package ar.edu.utn.frba.ddsi.frontend.web.admin.controllers;

import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.usuario.UsuarioContraseniaUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.usuario.UsuarioNombreUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.services.UsuarioService;
import ar.edu.utn.frba.ddsi.frontend.clients.notificaciones.dto.DestinatarioDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.notificaciones.dto.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.notificaciones.services.NotificacionService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('ADMIN')")
public class AdminPerfilController {
  private final NotificacionService notificacionService;
  private final UsuarioService usuarioService;

  @GetMapping({"/admin/perfil", "/views/admin/perfil.html"})
  public String mostrarPerfil(
      @SessionAttribute("userId") Long userId,
      Model model) {
    try {
      DestinatarioDTO contactoAdmin = notificacionService.getDestinatarioById("ADMINISTRADOR", userId);
      String email = (contactoAdmin != null && contactoAdmin.medioContacto() != null)
          ? contactoAdmin.medioContacto().valor()
          : "";
      model.addAttribute("emailAdministrativo", email);
    } catch (WebClientResponseException | WebClientRequestException ex) {
      log.error("Error obteniendo correo administrativo | userId={} mensaje={}", userId, ex.getMessage(), ex);
      model.addAttribute("emailAdministrativo", "");
      model.addAttribute("errorPerfil", "No se pudo cargar el correo administrativo. Por favor, probá de nuevo más tarde.");
    } catch (Exception ex) {
      log.error("Error inesperado cargando perfil de administrador | userId={} mensaje={}", userId, ex.getMessage(), ex);
      model.addAttribute("emailAdministrativo", "");
      model.addAttribute("errorPerfil", "No se pudo cargar el correo administrativo.");
    }

    return "admin/perfil";
  }

  @PostMapping("/admin/perfil/contacto")
  public String actualizarCorreoAdministrativo(
      @SessionAttribute("userId") Long userId,
      @RequestParam String email,
      RedirectAttributes redirectAttributes) {
    if (email == null || email.isBlank() || !email.contains("@")) {
      redirectAttributes.addFlashAttribute("mensajeError", "Ingresá un correo electrónico válido.");
      return "redirect:/admin/perfil";
    }

    try {
      notificacionService.updateDestinatario("ADMINISTRADOR", userId, new MedioContactoDTO("CORREO", email.trim()));
      redirectAttributes.addFlashAttribute("mensajeExito", "El correo administrativo se actualizó correctamente.");
    } catch (WebClientResponseException | WebClientRequestException ex) {
      log.error("Error actualizando correo administrativo | userId={} mensaje={}", userId, ex.getMessage(), ex);
      redirectAttributes.addFlashAttribute("mensajeError", "No se pudo actualizar el correo administrativo.");
    } catch (Exception ex) {
      log.error("Error inesperado actualizando correo administrativo | userId={} mensaje={}", userId, ex.getMessage(), ex);
      redirectAttributes.addFlashAttribute("mensajeError", "No se pudo actualizar el correo administrativo.");
    }

    return "redirect:/admin/perfil";
  }

  @PostMapping("/admin/perfil/usuario/nombre")
  public String cambiarNombreUsuario(
      @RequestParam String nombre,
      @RequestParam String contraseniaActual,
      HttpSession session,
      RedirectAttributes redirectAttributes) {
    try {
      usuarioService.cambiarNombre(new UsuarioNombreUpdateRequest(nombre, contraseniaActual));
      session.invalidate();
      return "redirect:/login?cuentaActualizada";
    } catch (WebClientResponseException ex) {
      String mensaje = ex.getStatusCode().value() == 409
          ? "Ese nombre de usuario ya está en uso."
          : ex.getStatusCode().value() == 401
            ? "La contraseña actual es incorrecta."
            : "No se pudo actualizar el nombre de usuario.";
      redirectAttributes.addFlashAttribute("errorUsuario", mensaje);
      return "redirect:/admin/perfil#form-nombre";
    } catch (WebClientRequestException ex) {
      redirectAttributes.addFlashAttribute("errorUsuario", "No se pudo conectar con el servicio de autenticación.");
      return "redirect:/admin/perfil#form-nombre";
    } catch (Exception ex) {
      String mensaje = ex.getMessage() != null && ex.getMessage().contains("409")
          ? "Ese nombre de usuario ya está en uso."
          : ex.getMessage() != null && ex.getMessage().contains("401")
            ? "La contraseña actual es incorrecta."
            : "No se pudo actualizar el nombre de usuario.";
      redirectAttributes.addFlashAttribute("errorUsuario", mensaje);
      return "redirect:/admin/perfil#form-nombre";
    }
  }

  @PostMapping("/admin/perfil/usuario/contrasenia")
  public String cambiarContraseniaUsuario(
      @RequestParam String contraseniaActual,
      @RequestParam String contraseniaNueva,
      HttpSession session,
      RedirectAttributes redirectAttributes) {
    try {
      usuarioService.cambiarContrasenia(new UsuarioContraseniaUpdateRequest(contraseniaActual, contraseniaNueva));
      session.invalidate();
      return "redirect:/login?cuentaActualizada";
    } catch (WebClientResponseException ex) {
      String mensaje = ex.getStatusCode().value() == 401
          ? "La contraseña actual es incorrecta."
          : "No se pudo actualizar la contraseña.";
      redirectAttributes.addFlashAttribute("errorUsuario", mensaje);
      return "redirect:/admin/perfil#form-contrasenia";
    } catch (WebClientRequestException ex) {
      redirectAttributes.addFlashAttribute("errorUsuario", "No se pudo conectar con el servicio de autenticación.");
      return "redirect:/admin/perfil#form-contrasenia";
    } catch (Exception ex) {
      String mensaje = ex.getMessage() != null && ex.getMessage().contains("401")
          ? "La contraseña actual es incorrecta."
          : "No se pudo actualizar la contraseña.";
      redirectAttributes.addFlashAttribute("errorUsuario", mensaje);
      return "redirect:/admin/perfil#form-contrasenia";
    }
  }
}
