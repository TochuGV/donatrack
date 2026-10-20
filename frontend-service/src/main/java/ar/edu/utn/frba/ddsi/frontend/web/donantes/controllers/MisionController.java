package ar.edu.utn.frba.ddsi.frontend.web.donantes.controllers;

import ar.edu.utn.frba.ddsi.common.dto.pageable.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaHumana.PersonaHumanaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaJuridica.PersonaJuridicaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.PersonaHumanaService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.PersonaJuridicaService;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.donante.MetricasDonanteResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.donante.MisionCompletadaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.ranking.PosicionRankingResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.enums.TipoDonante;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.services.DonanteService;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.services.RankingService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('DONANTE')")
public class MisionController {
  private final DonanteService donanteService;
  private final RankingService rankingService;
  private final PersonaHumanaService personaHumanaService;
  private final PersonaJuridicaService personaJuridicaService;
  @GetMapping("donantes/misiones")
  String listarRanking(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "1") int size,
      @SessionAttribute("userId") Long userId,
      Model model){

    Map<Long, String> parIdTipoDonante = this.obtenerIdDonante(userId);
    Map.Entry<Long, String> entry = parIdTipoDonante.entrySet().iterator().next();
    Long donanteId = entry.getKey();
    String tipoDonante = entry.getValue();

    MetricasDonanteResponse metricas = donanteService.findMetricas(donanteId, TipoDonante.valueOf(tipoDonante));
    PageResponse<MisionCompletadaResponse> pagInsignias = donanteService.findMisionesCompletadas(donanteId, TipoDonante.valueOf(tipoDonante), page, size);
    model.addAttribute("metricas", metricas);
    model.addAttribute("pagInsignias", pagInsignias);
    model.addAttribute("insignias", pagInsignias.content());

    PosicionRankingResponse rankingMes = null;
    String error = null;
    try {
      rankingMes = rankingService.findPosicionRankingMesAnterior(donanteId, tipoDonante);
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

  private Map<Long, String> obtenerIdDonante(Long userId) {
    try {
      PersonaHumanaResponse personaHumana = this.personaHumanaService.findByUserId(userId);
      if (personaHumana != null) {
        return Map.of(personaHumana.id(), "HUMANA");
      }
    } catch (Exception ignored) {}

    try {
      PersonaJuridicaResponse personaJuridica = this.personaJuridicaService.findByUserId(userId);
      if (personaJuridica != null) {
        return Map.of(personaJuridica.id(), "JURIDICA");
      }
    } catch (Exception ignored) {}

    throw new IllegalStateException("El usuario " + userId + " no tiene un perfil de donante asociado.");
  }

}
