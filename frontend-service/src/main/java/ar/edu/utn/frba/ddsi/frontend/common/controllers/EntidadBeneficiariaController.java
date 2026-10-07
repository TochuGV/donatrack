package ar.edu.utn.frba.ddsi.frontend.common.controllers;

import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.EntidadBeneficiariaService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class EntidadBeneficiariaController {
  private final EntidadBeneficiariaService entidadBeneficiariaService;

  @GetMapping("/donantes/entidades")
  String listarEntidades(
      @RequestParam(required = false) String razonSocial,
      Model model){
    List<EntidadBeneficiariaResponse> entidades = entidadBeneficiariaService.findAll(razonSocial);
    model.addAttribute("entidades", entidades);
    return "donantes/entidades";
  }

}
