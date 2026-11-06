package ar.edu.utn.frba.ddsi.frontend.web.entidades.controllers;

import ar.edu.utn.frba.ddsi.common.dto.error.ErrorResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.EntidadBeneficiariaService;
import ar.edu.utn.frba.ddsi.frontend.web.admin.dto.DonanteRegistroForm;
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

  @GetMapping({"/entidades-beneficiarias/perfil", "/views/entidades-beneficiarias/perfil.html"})
  public String mostrarPerfil(
      @SessionAttribute("userId") Long userId,
      Model model) {
    try {
      EntidadBeneficiariaResponse entidad = entidadBeneficiariaService.findByUserId(userId);

      model.addAttribute("entidad", entidad);

    } catch (WebClientResponseException | WebClientRequestException ex) {
      log.error("Error al obtener datos del perfil para el usuario {}: {}", userId, ex.getMessage());
      model.addAttribute("errorPerfil", "No se pudo cargar el perfil. Intente nuevamente más tarde.");
    } catch (Exception ex) {
      log.error("Error inesperado en perfil para usuario {}: {}", userId, ex.getMessage());
      model.addAttribute("errorPerfil", "No se encontró un perfil asociado a su usuario.");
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
        log.trace("No se pudo deserializar el cuerpo del error como ErrorResponse: {}", ex.getMessage());
      }
      return "Error de comunicación con el servicio de donaciones (" + wcre.getStatusCode().value() + ").";
    }
    return e.getMessage() != null ? e.getMessage() : "Ocurrió un error inesperado al procesar la solicitud.";
  }

  private void validarFormulario(EntidadBeneficiariaUpdateRequest form, BindingResult bindingResult) {
    // Se agrega el prefijo "direccion." al primer parámetro
    if (form.direccion().calle() == null || form.direccion().calle().isBlank()) {
      bindingResult.rejectValue("direccion.calle", "error.calle", "La calle de la dirección es obligatoria.");
    }
    if (form.direccion().altura() == null || form.direccion().altura() <= 0) {
      bindingResult.rejectValue("direccion.altura", "error.altura", "La altura debe ser un número positivo.");
    }
    if (form.direccion().ciudad() == null || form.direccion().ciudad().isBlank()) {
      bindingResult.rejectValue("direccion.ciudad", "error.ciudad", "La ciudad o localidad es obligatoria.");
    }
    if (form.direccion().provincia() == null || form.direccion().provincia().isBlank()) {
      bindingResult.rejectValue("direccion.provincia", "error.provincia", "La provincia es obligatoria.");
    }

    // razonSocial sí está en la raíz, por lo que queda igual
    if (form.razonSocial() == null || form.razonSocial().isBlank()) {
      bindingResult.rejectValue("razonSocial", "error.razonSocial", "La razón social de la organización es obligatoria.");
    }

    boolean hasRepValido = form.representantes() != null && form.representantes().stream()
        .anyMatch(r -> r.nombre() != null && !r.nombre().isBlank()
            && r.apellido() != null && !r.apellido().isBlank()
            && r.medioDeContacto().valor() != null && !r.medioDeContacto().valor().isBlank());

    // representantes también está en la raíz y valida la lista completa
    if (!hasRepValido) {
      bindingResult.rejectValue("representantes", "error.representantes", "Debe registrar al menos un representante con nombre, apellido y medio de contacto.");
    } else {
      boolean repIncompleto = form.representantes().stream()
          .anyMatch(r -> (r.nombre() != null && !r.nombre().isBlank()) &&
              (r.apellido() == null || r.apellido().isBlank() ||
                  r.medioDeContacto().valor() == null || r.medioDeContacto().valor().isBlank()));
      if (repIncompleto) {
        bindingResult.rejectValue("representantes", "error.representantes.incompleto", "Todos los representantes registrados deben incluir nombre, apellido y medio de contacto.");
      }
    }
  }

}
