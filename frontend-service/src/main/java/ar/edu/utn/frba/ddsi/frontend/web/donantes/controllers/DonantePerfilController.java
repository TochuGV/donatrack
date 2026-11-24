package ar.edu.utn.frba.ddsi.frontend.web.donantes.controllers;

import ar.edu.utn.frba.ddsi.common.dto.error.ErrorResponse;
import ar.edu.utn.frba.ddsi.common.dto.pageable.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.usuario.UsuarioContraseniaUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.usuario.UsuarioNombreUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.services.UsuarioService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaHumana.PersonaHumanaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaHumana.PersonaHumanaUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaHumana.MedioContactoHumanoDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaDonante.MedioContactoDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaJuridica.PersonaJuridicaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaJuridica.PersonaJuridicaUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.PersonaHumanaService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.PersonaJuridicaService;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.donante.MetricasDonanteResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.donante.InsigniaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.enums.TipoDonante;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.services.DonanteService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('DONANTE')")
public class DonantePerfilController {
  private final PersonaHumanaService personaHumanaService;
  private final PersonaJuridicaService personaJuridicaService;
  private final DonanteService donanteService;
  private final UsuarioService usuarioService;

  @GetMapping({"/donantes/perfil", "/views/donante/perfil.html"})
  public String mostrarPerfil(
      @SessionAttribute(value = "donanteId", required = false) Long donanteId,
      @SessionAttribute(value = "tipoDonante", required = false) String tipoDonante,
          Model model) {
    if (donanteId == null || tipoDonante == null) {
      throw WebClientResponseException.create(
          HttpStatus.SERVICE_UNAVAILABLE.value(),
          "Datos de sesión de donante no disponibles",
          HttpHeaders.EMPTY,
          new byte[0],
          null
      );
    }
    cargarModeloCompleto(donanteId, tipoDonante, model);
    return "donantes/perfil";
  }

  private void cargarMetricas(Long donanteId, TipoDonante tipoDonante, Model model) {
    String categoriaActual = "No disponible";
    long cantidadInsignias = 0;
    String errorMetricas = null;
    try {
      MetricasDonanteResponse metricas = donanteService.findMetricas(donanteId, tipoDonante);
      if (metricas != null && metricas.categoria() != null) {
        categoriaActual = metricas.categoria();
      }
    } catch (WebClientResponseException | WebClientRequestException ex) {
      errorMetricas = "No se pudo cargar la categoría actual.";
    }

    try {
      PageResponse<InsigniaResponse> paginaInsignias = donanteService.findInsignias(donanteId, tipoDonante, 0, 1);
      cantidadInsignias = paginaInsignias == null ? 0 : paginaInsignias.totalElements();
    } catch (WebClientResponseException | WebClientRequestException ex) {
      errorMetricas = errorMetricas == null
              ? "No se pudieron cargar las insignias."
              : errorMetricas + " No se pudieron cargar las insignias.";
    }
    model.addAttribute("categoriaActual", categoriaActual);
    model.addAttribute("cantidadInsignias", cantidadInsignias);
    model.addAttribute("errorMetricas", errorMetricas);
  }

  @PostMapping("/donantes/perfil/humana")
  public String actualizarPerfilHumano(
          @SessionAttribute("donanteId") Long donanteId,
          @SessionAttribute("tipoDonante") String tipoDonante,
          @Valid @ModelAttribute PersonaHumanaUpdateRequest request,
          BindingResult bindingResult,
          Model model,
          RedirectAttributes redirectAttributes) {

    try {
      TipoDonante tipo = TipoDonante.valueOf(tipoDonante);
      if (tipo != TipoDonante.HUMANA) {
        throw new IllegalArgumentException("El perfil no corresponde a una persona humana.");
      }
      validarFormularioHumano(request, bindingResult);
      if (bindingResult.hasErrors()) {
        cargarModeloCompleto(donanteId, tipoDonante, model);
        List<String> errores = bindingResult.getAllErrors().stream()
                .map(org.springframework.context.support.DefaultMessageSourceResolvable::getDefaultMessage)
                .toList();
        model.addAttribute("erroresValidacion", errores);
        return "donantes/perfil";
      }

      personaHumanaService.update(donanteId, request);
      redirectAttributes.addFlashAttribute("mensajeExito", "El perfil se actualizó correctamente.");
      return "redirect:/donantes/perfil";

    } catch (Exception ex) {
      cargarModeloCompleto(donanteId, tipoDonante, model);
      model.addAttribute("mensajeError", extraerMensajeError(ex));
      return "donantes/perfil";
    }
  }

  @PostMapping("/donantes/perfil/juridica")
  public String actualizarPerfilJuridico(
          @SessionAttribute("donanteId") Long donanteId,
          @SessionAttribute("tipoDonante") String tipoDonante,
          @Valid @ModelAttribute PersonaJuridicaUpdateRequest request,
          BindingResult bindingResult,
          Model model,
          RedirectAttributes redirectAttributes) {

    try {
      TipoDonante tipo = TipoDonante.valueOf(tipoDonante);
      if (tipo != TipoDonante.JURIDICA) {
        throw new IllegalArgumentException("El perfil no corresponde a una persona jurídica.");
      }
      validarFormularioJuridico(request, bindingResult);
      if (bindingResult.hasErrors()) {
        cargarModeloCompleto(donanteId, tipoDonante, model);
        List<String> errores = bindingResult.getAllErrors().stream()
                .map(org.springframework.context.support.DefaultMessageSourceResolvable::getDefaultMessage)
                .toList();
        model.addAttribute("erroresValidacion", errores);
        return "donantes/perfil";
      }

      personaJuridicaService.update(donanteId, request);
      redirectAttributes.addFlashAttribute("mensajeExito", "El perfil se actualizó correctamente.");
      return "redirect:/donantes/perfil";

    } catch (Exception ex) {
      cargarModeloCompleto(donanteId, tipoDonante, model);
      model.addAttribute("mensajeError", extraerMensajeError(ex));
      return "donantes/perfil";
    }
  }

  private void cargarModeloCompleto(Long donanteId, String tipoDonanteStr, Model model) {
    try {
      TipoDonante tipoDonante = TipoDonante.valueOf(tipoDonanteStr);
      model.addAttribute("tipoDonante", tipoDonante.name());

      if (tipoDonante == TipoDonante.HUMANA) {
        PersonaHumanaResponse persona = personaHumanaService.findById(donanteId);
        model.addAttribute("personaHumana", persona);
        List<MedioContactoHumanoDTO> contactos = persona.contactos() == null ? List.of() : persona.contactos();
        model.addAttribute("contactosPerfil", contactos);
        model.addAttribute("contactoPrincipal", contactos.stream().filter(MedioContactoHumanoDTO::esPreferido).findFirst().orElse(contactos.isEmpty() ? null : contactos.getFirst()));
      } else {
        PersonaJuridicaResponse persona = personaJuridicaService.findById(donanteId);
        model.addAttribute("personaJuridica", persona);
        List<MedioContactoDTO> contactos = persona.contactos() == null ? List.of() : persona.contactos();
        model.addAttribute("contactosPerfil", contactos);
        model.addAttribute("contactoPrincipal", contactos.isEmpty() ? null : contactos.getFirst());
      }
      cargarMetricas(donanteId, tipoDonante, model);

    } catch (WebClientResponseException | WebClientRequestException ex) {
      model.addAttribute("errorPerfil", "No se pudo cargar el perfil. Por favor, probá de nuevo más tarde.");
    } catch (Exception ex) {
      model.addAttribute("errorPerfil", "No se encontró un perfil asociado a tu usuario.");
    }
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

  private void validarFormularioHumano(PersonaHumanaUpdateRequest form, BindingResult bindingResult) {
    // La dirección y sus campos (calle, altura, etc.) ya son validados por los @NotNull y @NotBlank del DTO.
    // Los campos obligatorios del contacto también son validados por el DTO.
    if (form.contactos() != null && !form.contactos().isEmpty()) {
      boolean tieneCorreo = form.contactos().stream().anyMatch(c -> "CORREO".equalsIgnoreCase(c.tipo()));
      if (!tieneCorreo) {
        bindingResult.rejectValue("contactos", "error.contactos.correo", "Debe conservar al menos un correo electrónico registrado.");
      }
    }
  }

  private void validarFormularioJuridico(PersonaJuridicaUpdateRequest form, BindingResult bindingResult) {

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

  @PostMapping("/donantes/perfil/usuario/contrasenia")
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
      return "redirect:/donantes/perfil#form-contrasenia";
    } catch (WebClientRequestException ex) {
      redirectAttributes.addFlashAttribute("errorUsuario", "No se pudo conectar con el servicio de autenticación.");
      return "redirect:/donantes/perfil#form-contrasenia";
    } catch (Exception ex){
      String mensaje = ex.getMessage().contains("401")
          ? "La contraseña actual es incorrecta."
          : "No se pudo actualizar la contraseña.";
      redirectAttributes.addFlashAttribute("errorUsuario", mensaje);
      return "redirect:/donantes/perfil#form-contrasenia";
    }

  }
  @PostMapping("/donantes/perfil/usuario/nombre")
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
      return "redirect:/donantes/perfil#form-nombre";
    } catch (WebClientRequestException ex) {
      redirectAttributes.addFlashAttribute("errorUsuario", "No se pudo conectar con el servicio de autenticación.");
      return "redirect:/donantes/perfil#form-nombre";
    } catch (Exception ex){
      String mensaje = ex.getMessage().contains("409")
          ? "Ese nombre de usuario ya está en uso."
          : ex.getMessage().contains("401")
            ? "La contraseña actual es incorrecta."
            : "No se pudo actualizar el nombre de usuario.";
      redirectAttributes.addFlashAttribute("errorUsuario", mensaje);
      return "redirect:/donantes/perfil#form-nombre";
    }
  }

}



