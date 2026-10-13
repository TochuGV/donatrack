package ar.edu.utn.frba.ddsi.frontend.common.controllers;

import ar.edu.utn.frba.ddsi.common.dto.error.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.landing.MetricasLandingResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.DonacionService;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.EntidadBeneficiariaService;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.NecesidadService;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.PersonaHumanaService;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.PersonaJuridicaService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
@RequiredArgsConstructor
public class HomeController {
  private static final Logger LOGGER = LoggerFactory.getLogger(HomeController.class);

  private final NecesidadService necesidadService;
  private final DonacionService donacionService;
  private final PersonaHumanaService personaHumanaService;
  private final PersonaJuridicaService personaJuridicaService;
  private final EntidadBeneficiariaService entidadBeneficiariaService;

  @GetMapping({"/", "/landing", "/views/landing.html"})
  public String home(Model model) {
    PageResponse<NecesidadResponse> necesidades = null;
    MetricasLandingResponse metricas = null;

    try {
      necesidades = this.necesidadService.findAll(0, 9);
      metricas = this.donacionService.obtenerMetricasLanding();
    } catch (Exception ex) {
      LOGGER.warn("No se pudieron cargar todos los datos de la landing: {}", ex.getMessage());
    }
    model.addAttribute("necesidades", necesidades != null && necesidades.content() != null ? necesidades.content() : List.of());
    model.addAttribute("donacionesUltimoAnio", metricas != null ? metricas.donacionesUltimoAnio() : null);
    model.addAttribute("donantesRegistrados", metricas != null ? metricas.donantesRegistrados() : null);
    model.addAttribute("entidadesAliadas", metricas != null ? metricas.entidadesAliadas() : null);
    model.addAttribute("datosIncompletos", necesidades == null || metricas == null);
    return "landing";
  }

  @GetMapping("/favicon.ico")
  public String favicon() {
    return "redirect:/images/logo.svg";
  }

  @GetMapping("/mantenimiento")
  public String mostrarPantallaMantenimiento() {
    return "mantenimiento/index";
  }

  @GetMapping("/401")
  @ResponseStatus(HttpStatus.UNAUTHORIZED)
  public String unauthorized(Model model) {
    model.addAttribute("titulo", "No autorizado!");
    return "401";
  }

  @GetMapping("/403")
  @ResponseStatus(HttpStatus.FORBIDDEN)
  public String accessDenied(Model model) {
    model.addAttribute("titulo", "Acceso denegado!");
    model.addAttribute("mensaje", "No tiene permiso para acceder a este recurso.");
    return "403";
  }

  @GetMapping("/404")
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public String notFound(Model model) {
    model.addAttribute("titulo", "No encontrado!");
    return "404";
  }
}
