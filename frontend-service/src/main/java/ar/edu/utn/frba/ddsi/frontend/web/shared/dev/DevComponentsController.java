package ar.edu.utn.frba.ddsi.frontend.web.shared.dev;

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
    return "dev-components";
  }
}
