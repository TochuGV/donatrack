package ar.edu.utn.frba.ddsi.frontend.common.controllers;

import ar.edu.utn.frba.ddsi.frontend.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.frontend.donaciones.services.EntidadBeneficiariaService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class EntidadBeneficiariaController {
  private final EntidadBeneficiariaService entidadBeneficiariaService;

  @GetMapping("/donantes/entidades")
  String listarEntidades(Model model){
    List<EntidadBeneficiariaResponse> entidades = entidadBeneficiariaService.findAll();
    model.addAttribute("entidades", entidades);
    return "donantes/entidades";
  }

}
