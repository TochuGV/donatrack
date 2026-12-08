package ar.edu.utn.frba.ddsi.frontend.web.publico;


import ar.edu.utn.frba.ddsi.common.dto.pageable.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.landing.MetricasLandingResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.DonacionService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseStatus;

@Slf4j
@Controller
@RequiredArgsConstructor
public class HomeController {

  private final DonacionService donacionService;

  @GetMapping({"/", "/landing", "/views/landing.html"})
  public String home(Model model) {
    MetricasLandingResponse metricas = null;

    try {
      metricas = this.donacionService.obtenerMetricasLanding();
    } catch (Exception ex) {
      log.warn("No se pudieron cargar los datos de la landing | mensaje={}", ex.getMessage());
    }
    model.addAttribute("donacionesDestacadas", metricas != null && metricas.donacionesDestacadas() != null ? metricas.donacionesDestacadas() : List.of());
    model.addAttribute("donacionesUltimoAnio", metricas != null ? metricas.donacionesUltimoAnio() : null);
    model.addAttribute("donantesRegistrados", metricas != null ? metricas.donantesRegistrados() : null);
    model.addAttribute("entidadesAliadas", metricas != null ? metricas.entidadesAliadas() : null);
    model.addAttribute("datosIncompletos", metricas == null);
    return "landing";
  }

  @GetMapping("/favicon.ico")
  public String favicon() {
    return "redirect:/images/logo.svg";
  }

  @GetMapping("/mantenimiento")
  public String mostrarPantallaMantenimiento() {
    return "mantenimiento";
  }

  @RequestMapping(value = "/401", method = {RequestMethod.GET, RequestMethod.POST})
  @ResponseStatus(HttpStatus.UNAUTHORIZED)
  public String unauthorized(Model model) {
    model.addAttribute("titulo", "No autorizado!");
    return "error/401";
  }

  @RequestMapping(value = "/403", method = {RequestMethod.GET, RequestMethod.POST})
  @ResponseStatus(HttpStatus.FORBIDDEN)
  public String accessDenied(Model model) {
    model.addAttribute("titulo", "Acceso denegado!");
    model.addAttribute("mensaje", "No tiene permiso para acceder a este recurso.");
    return "error/403";
  }

  @RequestMapping(value = "/404", method = {RequestMethod.GET, RequestMethod.POST})
  @ResponseStatus(HttpStatus.NOT_FOUND)
  public String notFound(Model model) {
    model.addAttribute("titulo", "No encontrado!");
    return "error/404";
  }
}
