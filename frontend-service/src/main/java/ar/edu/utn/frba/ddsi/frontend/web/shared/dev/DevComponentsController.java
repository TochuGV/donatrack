package ar.edu.utn.frba.ddsi.frontend.web.shared.dev;

import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.donante.MisionEnProgresoDTO;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Profile({"dev", "test"})
@Controller
@RequestMapping("/dev")
public class DevComponentsController {

  @GetMapping("/components")
  public String components(Model model) {
    model.addAttribute("demoTitulo", "Galería de Componentes Estandarizados");
    model.addAttribute("demoDescripcion", "Entorno aislado para pruebas visuales, de accesibilidad (axe) y contrastes.");
    model.addAttribute("demoMisionCompletada",
        new MisionEnProgresoDTO("Hábil donador", "Realizá una donación que supere 1 bien.", 1, 1, 100.0));
    model.addAttribute("demoMisionActiva",
        new MisionEnProgresoDTO("Completitud", "Realizá donaciones en 2 categorías distintas.", 1, 2, 50.0));
    model.addAttribute("demoMisionProxima",
        new MisionEnProgresoDTO("Donaciones exitosas", "Lográ 3 donaciones recibidas exitosamente por entidades beneficiarias.", 0, 3, 0.0));
    return "dev-components";
  }
}
