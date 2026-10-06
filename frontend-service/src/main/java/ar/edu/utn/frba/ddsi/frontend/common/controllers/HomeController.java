package ar.edu.utn.frba.ddsi.frontend.common.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
  @GetMapping("/")
  public String home(Model model) {
    model.addAttribute("mensaje", "Hola Mundo!");
    return "index";
  }

  @GetMapping("/favicon.ico")
  public String favicon() {
    return "redirect:/images/logo.svg";
  }

  @GetMapping("/mantenimiento")
  public String mostrarPantallaMantenimiento() {
    return "mantenimiento/index";
  }
}
