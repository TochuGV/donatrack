package ar.edu.utn.frba.ddsi.frontend.users.entidades.controllers;

import ar.edu.utn.frba.ddsi.frontend.users.entidades.dto.RegistroEntidadBeneficiariaForm;
import ar.edu.utn.frba.ddsi.frontend.users.entidades.dto.RegistroResultado;
import ar.edu.utn.frba.ddsi.frontend.users.entidades.services.RegistroEntidadBeneficiariaService;
import jakarta.validation.Valid;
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
      log.warn("Error de validación de negocio al registrar entidad: {}", e.getMessage());
      model.addAttribute("mensajeError", e.getMessage());
      return "registro-entidad-beneficiaria";
    } catch (Exception e) {
      log.error("Error al registrar entidad beneficiaria: {}", e.getMessage(), e);
      model.addAttribute("mensajeError", "Ocurrió un problema al procesar el registro: " + e.getMessage());
      return "registro-entidad-beneficiaria";
    }
  }
}