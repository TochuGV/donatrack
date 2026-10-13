package ar.edu.utn.frba.ddsi.frontend.donantes;

import ar.edu.utn.frba.ddsi.common.dto.error.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.donante.MetricasDonanteResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.donante.MisionCompletadaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.ranking.PosicionRankingResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.ranking.RankingResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.enums.TipoDonante;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.services.DonanteService;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.services.RankingService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('DONANTE')")
public class MisionController {
  private final DonanteService donanteService;
  private final RankingService rankingService;
  @GetMapping("donantes/misiones")
  String listarRanking(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "1") int size,
      Model model){
    Long idHardcodeado = 1L;
    TipoDonante tipoHardcodeado = TipoDonante.HUMANA;
    MetricasDonanteResponse metricas = donanteService.findMetricas(idHardcodeado, tipoHardcodeado);
    PageResponse<MisionCompletadaResponse> pagInsignias = donanteService.findMisionesCompletadas(idHardcodeado, tipoHardcodeado, page, size);
    model.addAttribute("metricas", metricas);
    model.addAttribute("pagInsignias", pagInsignias);
    model.addAttribute("insignias", pagInsignias.content());

    PosicionRankingResponse rankingMes = null;
    String error = null;
    try {
      rankingMes = rankingService.findPosicionRankingMesAnterior(idHardcodeado, tipoHardcodeado.name());
    } catch (WebClientResponseException ex) {
      if (ex.getStatusCode().value() == 404) {
        error = "No se genero el ranking del mes pasado.";
      } else {
        throw ex;
      }
    }
    model.addAttribute("rankingMes", rankingMes);

    model.addAttribute("error", error);
    return "donantes/misiones";
  }


}
