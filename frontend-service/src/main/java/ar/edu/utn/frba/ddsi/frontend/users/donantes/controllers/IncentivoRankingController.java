package ar.edu.utn.frba.ddsi.frontend.users.donantes.controllers;

import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.ranking.AnioRegistradoResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.ranking.RankingResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.services.RankingService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;
import java.util.Map;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('DONANTE')")
public class IncentivoRankingController {

  private final RankingService rankingService;

  // Mapa auxiliar para mostrar los nombres de los meses en el HTML
  private static final Map<Integer, String> NOMBRES_MESES = Map.ofEntries(
      Map.entry(1, "Enero"), Map.entry(2, "Febrero"), Map.entry(3, "Marzo"),
      Map.entry(4, "Abril"), Map.entry(5, "Mayo"), Map.entry(6, "Junio"),
      Map.entry(7, "Julio"), Map.entry(8, "Agosto"), Map.entry(9, "Septiembre"),
      Map.entry(10, "Octubre"), Map.entry(11, "Noviembre"), Map.entry(12, "Diciembre")
  );

  @GetMapping("donantes/ranking")
  public String mostrarRanking(
      @RequestParam(required = false) Integer anio,
      @RequestParam(required = false) Integer mes,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "1") int size,
      Model model){

    List<AnioRegistradoResponse> registros = rankingService.findAniosRegistrados();

    if (registros == null || registros.isEmpty()) {
      model.addAttribute("ranking", null);
      model.addAttribute("aniosDisponibles", List.of());
      model.addAttribute("mesesDisponibles", List.of());
      return "donantes/ranking";
    }


    AnioRegistradoResponse anioSeleccionadoObj = null;
    if (anio != null) {
      anioSeleccionadoObj = registros.stream()
          .filter(r -> r.anio().equals(anio))
          .findFirst()
          .orElse(null);
    }

    if (anioSeleccionadoObj == null) {
      anioSeleccionadoObj = registros.get(0);
    }
    int anioFinal = anioSeleccionadoObj.anio();


    List<Integer> mesesValidos = anioSeleccionadoObj.meses();

    int mesFinal;
    if (mes != null && mesesValidos.contains(mes)) {
      mesFinal = mes;
    } else {
      mesFinal = mesesValidos.get(0);
    }

    RankingResponse ranking = null;
    String error = null;
    try {
      ranking = rankingService.findRankingByFecha(anioFinal, mesFinal, page, size);
    } catch (WebClientResponseException ex) {
      if (ex.getStatusCode().value() == 404) {
        error = "No hay registros de ranking disponibles para la fecha seleccionada.";
      } else {
        throw ex;
      }
    }

    model.addAttribute("registros", registros); // Lista completa para extraer los años
    model.addAttribute("mesesValidos", mesesValidos); // Meses correspondientes al año elegido
    model.addAttribute("anioSeleccionado", anioFinal);
    model.addAttribute("mesSeleccionado", mesFinal);
    model.addAttribute("nombresMeses", NOMBRES_MESES); // Mapa para traducir número a texto (ej: 9 -> Septiembre)
    model.addAttribute("ranking", ranking);
    model.addAttribute("errorMensaje", error);
    return "donantes/ranking";
  }
}
