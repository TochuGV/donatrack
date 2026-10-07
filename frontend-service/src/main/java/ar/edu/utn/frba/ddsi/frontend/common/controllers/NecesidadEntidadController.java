package ar.edu.utn.frba.ddsi.frontend.common.controllers;

import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.necesidad.NecesidadResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.NecesidadService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class NecesidadEntidadController {
  private final NecesidadService necesidadService;

  @GetMapping({"/entidades-beneficiarias/necesidades", "/views/entidad-beneficiaria/necesidades.html"})
  String listarNecesidades(Model model) {
    List<NecesidadResponse> necesidades = necesidadService.findAll();
    model.addAttribute("necesidades", necesidades);
    return "entidades-beneficiarias/necesidades";
  }
}
