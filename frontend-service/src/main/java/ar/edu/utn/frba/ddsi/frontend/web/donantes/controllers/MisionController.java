package ar.edu.utn.frba.ddsi.frontend.web.donantes.controllers;

import ar.edu.utn.frba.ddsi.common.dto.pageable.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.donante.MetricasDonanteResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.donante.MisionCompletadaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.ranking.PosicionRankingResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.enums.TipoDonante;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.services.DonanteService;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.services.RankingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;

@Slf4j
@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('DONANTE')")
public class MisionController {
  private static final int DEFAULT_SIZE_INSIGNIAS = 8;

  private final DonanteService donanteService;
  private final RankingService rankingService;

  @GetMapping("donantes/misiones")
  String listarRanking(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "8") int size,
      @SessionAttribute(value = "donanteId", required = false) Long donanteId,
      @SessionAttribute(value = "tipoDonante", required = false) String tipoDonante,
      Model model) {

    if (donanteId == null || tipoDonante == null) {
      throw new IllegalStateException("Datos de sesión de donante no disponibles");
    }

    int paginaEfectiva = Math.max(0, page);
    int tamanoEfectivo = (size > 0 && size <= 100) ? size : DEFAULT_SIZE_INSIGNIAS;

    boolean misionesDisponibles = true;
    MetricasDonanteResponse metricas = null;
    PageResponse<MisionCompletadaResponse> pagInsignias = null;
    PosicionRankingResponse rankingMes = null;
    String error = null;

    try {
      metricas = donanteService.findMetricas(donanteId, TipoDonante.valueOf(tipoDonante));
      pagInsignias = donanteService.findMisionesCompletadas(donanteId, TipoDonante.valueOf(tipoDonante), paginaEfectiva, tamanoEfectivo);
      rankingMes = rankingService.findPosicionRankingMesAnterior(donanteId, tipoDonante);
      if (rankingMes == null) {
        error = "No se genero el ranking del mes pasado.";
      }
    } catch (RuntimeException e) {
      log.warn("Sección de misiones no disponible | donanteId={} mensaje={}", donanteId, e.getMessage());
      misionesDisponibles = false;
    }

    model.addAttribute("misionesDisponibles", misionesDisponibles);
    model.addAttribute("metricas", metricas);
    model.addAttribute("pagInsignias", pagInsignias);
    model.addAttribute("insignias", pagInsignias != null ? pagInsignias.content() : null);
    model.addAttribute("rankingMes", rankingMes);
    model.addAttribute("error", error);

    return "donantes/misiones";
  }
}
