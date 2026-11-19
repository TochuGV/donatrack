package ar.edu.utn.frba.ddsi.frontend.web.entidades.controllers;

import ar.edu.utn.frba.ddsi.frontend.web.entidades.dto.RegistroEntidadBeneficiariaForm;
import ar.edu.utn.frba.ddsi.frontend.web.entidades.dto.RegistroResultado;
import ar.edu.utn.frba.ddsi.frontend.web.entidades.services.RegistroEntidadBeneficiariaService;
import jakarta.validation.Valid;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Slf4j
@Controller
@RequiredArgsConstructor
public class RegistroEntidadBeneficiariaController {

  private static final Pattern EMAIL_PATTERN =
      Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
  private static final Pattern PHONE_PATTERN =
      Pattern.compile("^[+]?[0-9\\s()-]{6,20}$");

  private final RegistroEntidadBeneficiariaService registroService;

  @GetMapping({"/registrarse/entidad-beneficiaria", "/registrarse/entidad", "/registro-entidad"})
  public String mostrarFormulario(Model model) {
    model.addAttribute("activeTab", "registro-entidad");
    if (!model.containsAttribute("form")) {
      model.addAttribute("form", new RegistroEntidadBeneficiariaForm());
    }
    return "registro-entidad-beneficiaria";
  }

  @PostMapping({"/registrarse/entidad-beneficiaria", "/registrarse/entidad", "/registro-entidad"})
  public String procesarRegistro(
      @Valid @ModelAttribute("form") RegistroEntidadBeneficiariaForm form,
      BindingResult result,
      Model model) {

    model.addAttribute("activeTab", "registro-entidad");
    validarMedioContactoSegunTipo(form, result);

    if (result.hasErrors()) {
      java.util.List<String> errores = result.getAllErrors().stream()
          .map(org.springframework.context.support.DefaultMessageSourceResolvable::getDefaultMessage)
          .filter(java.util.Objects::nonNull)
          .filter(s -> !s.isBlank())
          .distinct()
          .toList();
      model.addAttribute("erroresValidacion", errores);
      return "registro-entidad-beneficiaria";
    }

    try {
      RegistroResultado resultado = this.registroService.registrar(form);
      model.addAttribute("resultado", resultado);
      model.addAttribute("mensajeExito", "¡Entidad registrada con éxito!");
      return "registro-entidad-beneficiaria";
    } catch (IllegalArgumentException e) {
      log.warn("Error de validación de negocio registrando entidad | mensaje={}", e.getMessage());
      model.addAttribute("mensajeError", e.getMessage());
      return "registro-entidad-beneficiaria";
    } catch (Exception e) {
      log.error("Error registrando entidad beneficiaria | mensaje={}", e.getMessage(), e);
      model.addAttribute("mensajeError", "Ocurrió un problema al procesar el registro: " + e.getMessage());
      return "registro-entidad-beneficiaria";
    }
  }

  private void validarMedioContactoSegunTipo(RegistroEntidadBeneficiariaForm form, BindingResult result) {
    if (result.hasFieldErrors("medioContactoValor") || form.getMedioContactoValor() == null) {
      return;
    }
    String valor = form.getMedioContactoValor().trim();
    String tipo = form.getMedioContactoTipo() != null ? form.getMedioContactoTipo().trim().toUpperCase() : "CORREO";

    if ("CORREO".equals(tipo)) {
      if (!EMAIL_PATTERN.matcher(valor).matches()) {
        result.rejectValue(
            "medioContactoValor",
            "formato.correo.invalido",
            "Ingresá un correo electrónico válido con '@' y dominio (ej: contacto@comedor.org)"
        );
      }
    } else if ("WHATSAPP".equals(tipo) || "SMS".equals(tipo)) {
      if (!PHONE_PATTERN.matcher(valor).matches()) {
        result.rejectValue(
            "medioContactoValor",
            "formato.telefono.invalido",
            "Ingresá un número de teléfono o WhatsApp válido de entre 6 y 20 dígitos (ej: 11 4455-6677)"
        );
      }
    }
  }
}
