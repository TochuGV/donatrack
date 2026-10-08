package ar.edu.utn.frba.ddsi.frontend.donantes;

import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.donante.MetricasDonanteResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.ranking.PosicionRankingResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.enums.TipoDonante;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.services.DonanteService;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.services.RankingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class MisionController {
  private final DonanteService donanteService;
  private final RankingService rankingService;
  @GetMapping("donantes/misiones")
  String listarRanking(
      //@RequestParam Long id,
      //@RequestParam TipoDonante tipoDonante,
      Model model){
    Long idHardcodeado = 1L;
    TipoDonante tipoHardcodeado = TipoDonante.HUMANA;

    MetricasDonanteResponse metricas = donanteService.findMetricas(idHardcodeado, tipoHardcodeado);
    model.addAttribute("metricas", metricas);
    PosicionRankingResponse rankingMes = rankingService.findPosicionRankingMesAnterior(idHardcodeado, tipoHardcodeado.name());
    model.addAttribute("rankingMes", rankingMes);
    return "donantes/misiones";
  }


}
