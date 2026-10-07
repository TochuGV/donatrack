package ar.edu.utn.frba.ddsi.frontend.common.controllers;

import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.donante.MetricasDonanteResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.enums.TipoDonante;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.services.DonanteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class MisionController {
  private final DonanteService donanteService;
  @GetMapping("donantes/misiones")
  String listarRanking(
      //@RequestParam Long id,
      //@RequestParam TipoDonante tipoDonante,
      Model model){
    Long idHardcodeado = 1L;
    TipoDonante tipoHardcodeado = TipoDonante.HUMANA;

    MetricasDonanteResponse metricas = donanteService.findMetricas(idHardcodeado, tipoHardcodeado);
    model.addAttribute("metricas", metricas);
    return "donantes/misiones";
  }
}
