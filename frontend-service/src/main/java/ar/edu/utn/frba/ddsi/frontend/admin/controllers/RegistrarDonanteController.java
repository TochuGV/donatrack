package ar.edu.utn.frba.ddsi.frontend.admin.controllers;

import ar.edu.utn.frba.ddsi.common.dto.error.ErrorResponse;
import ar.edu.utn.frba.ddsi.frontend.admin.dto.ContactoItemForm;
import ar.edu.utn.frba.ddsi.frontend.admin.dto.DonanteRegistroForm;
import ar.edu.utn.frba.ddsi.frontend.admin.dto.RepresentanteItemForm;
import ar.edu.utn.frba.ddsi.frontend.admin.mappers.DonanteRegistroViewMapper;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaHumana.PersonaHumanaCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaHumana.PersonaHumanaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaJuridica.PersonaJuridicaCreateRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaJuridica.PersonaJuridicaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.PersonaHumanaService;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.PersonaJuridicaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Objects;

@Slf4j
@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class RegistrarDonanteController {

  private final PersonaHumanaService personaHumanaService;
  private final PersonaJuridicaService personaJuridicaService;
  private final DonanteRegistroViewMapper viewMapper;

  @GetMapping("/admin/registrar-donante")
  public String mostrarFormulario(@RequestParam(required = false) String returnUrl, Model model) {
    if (!model.containsAttribute("donanteForm")) {
      DonanteRegistroForm form = new DonanteRegistroForm();
      form.getContactos().add(new ContactoItemForm("CORREO", "", true));
      form.getRepresentantes().add(new RepresentanteItemForm("", "", "CORREO", ""));
      if (returnUrl != null && !returnUrl.isBlank() && returnUrl.startsWith("/") && !returnUrl.startsWith("//")) {
        form.setReturnUrl(returnUrl.trim());
      }
      model.addAttribute("donanteForm", form);
    }
    return "admin/registrar-donante";
  }

  @PreAuthorize("hasRole('ADMIN') and hasAnyAuthority('GESTIONAR_DONANTES')")
  @PostMapping("/admin/registrar-donante")
  public String registrarDonante(@ModelAttribute("donanteForm") DonanteRegistroForm form,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {

    validarFormulario(form, bindingResult);

    if (bindingResult.hasErrors()) {
      List<String> errores = bindingResult.getAllErrors().stream()
          .map(DefaultMessageSourceResolvable::getDefaultMessage)
          .filter(Objects::nonNull)
          .filter(s -> !s.isBlank())
          .distinct()
          .toList();
      model.addAttribute("erroresValidacion", errores);
      return "admin/registrar-donante";
    }

    try {
      Long idGenerado;
      String tipo = form.getTipoDonante() != null ? form.getTipoDonante().toUpperCase() : "HUMANA";
      String nombreIdentificador;

      if ("JURIDICA".equalsIgnoreCase(tipo)) {
        PersonaJuridicaCreateRequest req = viewMapper.toPersonaJuridicaRequest(form);
        PersonaJuridicaResponse res = personaJuridicaService.create(req);
        idGenerado = res.id();
        nombreIdentificador = res.razonSocial();
      } else {
        PersonaHumanaCreateRequest req = viewMapper.toPersonaHumanaRequest(form);
        PersonaHumanaResponse res = personaHumanaService.create(req);
        idGenerado = res.id();
        nombreIdentificador = res.nombre() + " " + res.apellido();
      }

      log.info("Donante registrado exitosamente: id={}, tipo={}", idGenerado, tipo);
      redirectAttributes.addFlashAttribute("mensajeExito", "¡Donante " + nombreIdentificador + " registrado con éxito!");

      if (form.getReturnUrl() != null && !form.getReturnUrl().isBlank()
          && form.getReturnUrl().startsWith("/") && !form.getReturnUrl().startsWith("//")) {
        String url = form.getReturnUrl().trim();
        String separator = url.contains("?") ? "&" : "?";
        return "redirect:" + url + separator + "donanteId=" + idGenerado + "&tipoDonante=" + tipo;
      }

      return "redirect:/admin/registrar-donante";

    } catch (Exception e) {
      log.error("Error al registrar donante", e);
      String mensaje = extraerMensajeError(e);
      model.addAttribute("mensajeError", "Error al registrar el donante: " + mensaje);
      return "admin/registrar-donante";
    }
  }

  private void validarFormulario(DonanteRegistroForm form, BindingResult bindingResult) {
    if (form.getCalle() == null || form.getCalle().isBlank()) {
      bindingResult.rejectValue("calle", "error.calle", "La calle de la dirección es obligatoria.");
    }
    if (form.getAltura() == null || form.getAltura() <= 0) {
      bindingResult.rejectValue("altura", "error.altura", "La altura debe ser un número positivo.");
    }
    if (form.getCiudad() == null || form.getCiudad().isBlank()) {
      bindingResult.rejectValue("ciudad", "error.ciudad", "La ciudad o localidad es obligatoria.");
    }
    if (form.getProvincia() == null || form.getProvincia().isBlank()) {
      bindingResult.rejectValue("provincia", "error.provincia", "La provincia es obligatoria.");
    }

    if (!Boolean.TRUE.equals(form.getAceptoTerminos())) {
      bindingResult.rejectValue("aceptoTerminos", "error.terminos", "Debe confirmar que el donante aceptó los términos y condiciones.");
    }

    boolean hasContactoValido = form.getContactos() != null && form.getContactos().stream()
        .anyMatch(c -> c.getValor() != null && !c.getValor().isBlank());

    if ("JURIDICA".equalsIgnoreCase(form.getTipoDonante())) {
      if (form.getRazonSocial() == null || form.getRazonSocial().isBlank()) {
        bindingResult.rejectValue("razonSocial", "error.razonSocial", "La razón social de la organización es obligatoria.");
      }
      if (form.getNumeroDocumentoJuridica() == null || form.getNumeroDocumentoJuridica().isBlank()) {
        bindingResult.rejectValue("numeroDocumentoJuridica", "error.cuit", "El CUIT de la organización es obligatorio.");
      }
      if (form.getRubroNombre() == null || form.getRubroNombre().isBlank()) {
        bindingResult.rejectValue("rubroNombre", "error.rubroNombre", "El rubro de la organización es obligatorio.");
      }
      if (!hasContactoValido) {
        bindingResult.rejectValue("contactos", "error.contactos", "Debe registrar al menos un medio de contacto para la organización.");
      }
      boolean hasRepValido = form.getRepresentantes() != null && form.getRepresentantes().stream()
          .anyMatch(r -> r.getNombre() != null && !r.getNombre().isBlank()
                      && r.getApellido() != null && !r.getApellido().isBlank()
                      && r.getValorContacto() != null && !r.getValorContacto().isBlank());
      if (!hasRepValido) {
        bindingResult.rejectValue("representantes", "error.representantes", "Debe registrar al menos un representante con nombre, apellido y medio de contacto.");
      } else {
        boolean repIncompleto = form.getRepresentantes().stream()
            .anyMatch(r -> (r.getNombre() != null && !r.getNombre().isBlank()) &&
                           (r.getApellido() == null || r.getApellido().isBlank() ||
                            r.getValorContacto() == null || r.getValorContacto().isBlank()));
        if (repIncompleto) {
          bindingResult.rejectValue("representantes", "error.representantes.incompleto", "Todos los representantes registrados deben incluir nombre, apellido y medio de contacto.");
        }
      }
    } else {
      if (form.getNombre() == null || form.getNombre().isBlank()) {
        bindingResult.rejectValue("nombre", "error.nombre", "El nombre es obligatorio.");
      }
      if (form.getApellido() == null || form.getApellido().isBlank()) {
        bindingResult.rejectValue("apellido", "error.apellido", "El apellido es obligatorio.");
      }
      if (form.getNumeroDocumento() == null || form.getNumeroDocumento().isBlank()) {
        bindingResult.rejectValue("numeroDocumento", "error.numeroDocumento", "El número de documento es obligatorio.");
      }
      if (!hasContactoValido) {
        bindingResult.rejectValue("contactos", "error.contactos", "Debe registrar al menos un medio de contacto.");
      }
    }
  }

  private String extraerMensajeError(Exception e) {
    if (e instanceof WebClientResponseException wcre) {
      if (wcre.getStatusCode().value() == 409) {
        return "El medio de contacto o documento ya se encuentra registrado a nombre de otro donante.";
      }
      try {
        ErrorResponse err = wcre.getResponseBodyAs(ErrorResponse.class);
        if (err != null && err.message() != null && !err.message().isBlank()) {
          return err.message();
        }
      } catch (Exception ex) {
        log.trace("No se pudo deserializar el cuerpo del error como ErrorResponse: {}", ex.getMessage());
      }
      if (wcre.getStatusCode().value() == 400) {
        return "Los datos ingresados no son válidos para registrar al donante. Verifique la dirección y formato de datos.";
      }
      return "Error de comunicación con el servicio de donaciones (" + wcre.getStatusCode().value() + ").";
    }
    return e.getMessage() != null ? e.getMessage() : "Ocurrió un error inesperado al registrar el donante.";
  }
}
