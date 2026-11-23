package ar.edu.utn.frba.ddsi.frontend.web.entidades.controllers;

import ar.edu.utn.frba.ddsi.common.dto.error.ErrorResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.usuario.UsuarioContraseniaUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.usuario.UsuarioNombreUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.services.UsuarioService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.EntidadBeneficiariaService;
import ar.edu.utn.frba.ddsi.frontend.web.admin.dto.DonanteRegistroForm;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('ENTIDAD_BENEFICIARIA')")
public class EntidadPerfilController {
  private final EntidadBeneficiariaService entidadBeneficiariaService;
  private final UsuarioService usuarioService;

  @GetMapping({"/entidades-beneficiarias/perfil", "/views/entidades-beneficiarias/perfil.html"})
  public String mostrarPerfil(
      @SessionAttribute("userId") Long userId,
      Model model) {
    try {
      EntidadBeneficiariaResponse entidad = entidadBeneficiariaService.findByUserId(userId);

      model.addAttribute("entidad", entidad);

    } catch (WebClientResponseException | WebClientRequestException ex) {
      log.error("Error obteniendo datos de perfil de entidad | userId={} mensaje={}", userId, ex.getMessage(), ex);
      model.addAttribute("errorPerfil", "No se pudo cargar el perfil. Por favor, probá de nuevo más tarde.");
    } catch (Exception ex) {
      log.error("Error inesperado cargando perfil de entidad | userId={} mensaje={}", userId, ex.getMessage(), ex);
      model.addAttribute("errorPerfil", "No se encontró un perfil asociado a tu usuario.");
    }

    return "entidades-beneficiarias/perfil";
  }

  @PostMapping({"/entidades-beneficiarias/perfil", "/views/entidades-beneficiarias/perfil.html"})
  public String actualizarPerfil(
      @SessionAttribute("userId") Long userId,
      @Valid @ModelAttribute EntidadBeneficiariaUpdateRequest request,
      BindingResult bindingResult,
      Model model,
      RedirectAttributes redirectAttributes) {

    try {
      EntidadBeneficiariaResponse entidad = entidadBeneficiariaService.findByUserId(userId);

      validarFormulario(request, bindingResult);

      if (bindingResult.hasErrors()) {
        model.addAttribute("entidad", entidad);
        List<String> errores = bindingResult.getAllErrors().stream()
            .map(org.springframework.context.support.DefaultMessageSourceResolvable::getDefaultMessage)
            .toList();
        model.addAttribute("erroresValidacion", errores);
        return "entidades-beneficiarias/perfil";
      }

      entidadBeneficiariaService.update(entidad.id(), request);

      // Éxito: Guardamos el mensaje temporalmente y redirigimos
      redirectAttributes.addFlashAttribute("mensajeExito", "El perfil se actualizó correctamente.");
      return "redirect:/entidades-beneficiarias/perfil";

    } catch (WebClientResponseException ex) {
      recargarModelo(userId, model);
      model.addAttribute("mensajeError", extraerMensajeError(ex));
      return "entidades-beneficiarias/perfil";

    } catch (Exception ex) {
      recargarModelo(userId, model);
      model.addAttribute("mensajeError", extraerMensajeError(ex));
      return "entidades-beneficiarias/perfil";
    }
  }

  private void recargarModelo(Long userId, Model model) {
    try {
      model.addAttribute("entidad", entidadBeneficiariaService.findByUserId(userId));
    } catch (Exception ignored) {}
  }

  private String extraerMensajeError(Exception e) {
    if (e instanceof WebClientResponseException wcre) {
      try {
        ErrorResponse err = wcre.getResponseBodyAs(ErrorResponse.class);
        if (err != null && err.message() != null && !err.message().isBlank()) {
          return err.message();
        }
      } catch (Exception ex) {
        log.trace("No se pudo deserializar ErrorResponse | mensaje={}", ex.getMessage());
      }
      return "Error de comunicación con el servicio de donaciones (" + wcre.getStatusCode().value() + ").";
    }
    return e.getMessage() != null ? e.getMessage() : "Ocurrió un error inesperado al procesar la solicitud.";
  }

  private void validarFormulario(EntidadBeneficiariaUpdateRequest form, BindingResult bindingResult) {
    if (form.representantes() != null && !form.representantes().isEmpty()) {
      boolean repIncompleto = form.representantes().stream()
          .anyMatch(r -> (r.nombre() != null && !r.nombre().isBlank()) &&
              (r.apellido() == null || r.apellido().isBlank() ||
                  r.medioDeContacto() == null || r.medioDeContacto().valor() == null || r.medioDeContacto().valor().isBlank()));

      if (repIncompleto) {
        bindingResult.rejectValue("representantes", "error.representantes.incompleto", "Todos los representantes registrados deben incluir nombre, apellido y medio de contacto.");
      }
    }
  }

  @PostMapping("/entidades-beneficiarias/perfil/usuario/contrasenia")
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
      return "redirect:/entidades-beneficiarias/perfil#form-contrasenia";
    } catch (WebClientRequestException ex) {
      redirectAttributes.addFlashAttribute("errorUsuario", "No se pudo conectar con el servicio de autenticación.");
      return "redirect:/entidades-beneficiarias/perfil#form-contrasenia";
    } catch (Exception ex){
      String mensaje = ex.getMessage().contains("401")
          ? "La contraseña actual es incorrecta."
          : "No se pudo actualizar la contraseña.";
      redirectAttributes.addFlashAttribute("errorUsuario", mensaje);
      return "redirect:/entidades-beneficiarias/perfil#form-contrasenia";
    }

  }
  @PostMapping("/entidades-beneficiarias/perfil/usuario/nombre")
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
      return "redirect:/entidades-beneficiarias/perfil#form-nombre";
    } catch (WebClientRequestException ex) {
      redirectAttributes.addFlashAttribute("errorUsuario", "No se pudo conectar con el servicio de autenticación.");
      return "redirect:/entidades-beneficiarias/perfil#form-nombre";
    } catch (Exception ex){
      String mensaje = ex.getMessage().contains("409")
          ? "Ese nombre de usuario ya está en uso."
          : ex.getMessage().contains("401")
            ? "La contraseña actual es incorrecta."
            : "No se pudo actualizar el nombre de usuario.";
      redirectAttributes.addFlashAttribute("errorUsuario", mensaje);
      return "redirect:/entidades-beneficiarias/perfil#form-nombre";
    }
  }

}
