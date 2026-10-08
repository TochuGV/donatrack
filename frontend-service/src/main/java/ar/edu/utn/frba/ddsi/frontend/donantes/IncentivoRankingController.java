package ar.edu.utn.frba.ddsi.frontend.donantes;

import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.ranking.AnioRegistradoResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.ranking.RankingResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.services.RankingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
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
      Model model){

    // 1. Traemos del backend todos los años y meses que realmente tienen registros
    List<AnioRegistradoResponse> registros = rankingService.findAniosRegistrados();

    // Si no hay ningún ranking generado en el sistema todavía:
    if (registros == null || registros.isEmpty()) {
      model.addAttribute("ranking", null);
      model.addAttribute("aniosDisponibles", List.of());
      model.addAttribute("mesesDisponibles", List.of());
      return "donantes/ranking";
    }

    // 2. Validar / Seleccionar el Año
    AnioRegistradoResponse anioSeleccionadoObj = null;
    if (anio != null) {
      anioSeleccionadoObj = registros.stream()
          .filter(r -> r.anio().equals(anio))
          .findFirst()
          .orElse(null);
    }
    // Si el año no vino o no existe en los registros, elegimos el primero (el más reciente)
    if (anioSeleccionadoObj == null) {
      anioSeleccionadoObj = registros.get(0);
    }
    int anioFinal = anioSeleccionadoObj.anio();

    // 3. Obtener la lista de meses válidos para ese año
    List<Integer> mesesValidos = anioSeleccionadoObj.meses();

    // 4. Validar / Seleccionar el Mes
    int mesFinal;
    if (mes != null && mesesValidos.contains(mes)) {
      mesFinal = mes;
    } else {
      // Si el mes no vino o no pertenece a los meses válidos de ese año, elegimos el primero disponible
      mesFinal = mesesValidos.get(0);
    }

    // 5. Consultar el ranking al backend para ese año y mes exactos
    RankingResponse ranking = rankingService.findRankingByFecha(anioFinal, mesFinal);

    // 6. Enviar todo al modelo para Thymeleaf
    model.addAttribute("registros", registros); // Lista completa para extraer los años
    model.addAttribute("mesesValidos", mesesValidos); // Meses correspondientes al año elegido
    model.addAttribute("anioSeleccionado", anioFinal);
    model.addAttribute("mesSeleccionado", mesFinal);
    model.addAttribute("nombresMeses", NOMBRES_MESES); // Mapa para traducir número a texto (ej: 9 -> Septiembre)
    model.addAttribute("ranking", ranking);

    return "donantes/ranking";
  }
}
