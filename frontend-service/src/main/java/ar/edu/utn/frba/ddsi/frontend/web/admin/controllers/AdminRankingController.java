package ar.edu.utn.frba.ddsi.frontend.web.admin.controllers;

import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.ranking.AnioRegistradoResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.ranking.RankingResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.services.RankingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

@Slf4j
@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminRankingController {

  private final RankingService rankingService;
  private final ObjectMapper objectMapper = new ObjectMapper();

  private static final Map<Integer, String> NOMBRES_MESES = Map.ofEntries(
      Map.entry(1, "Enero"), Map.entry(2, "Febrero"), Map.entry(3, "Marzo"),
      Map.entry(4, "Abril"), Map.entry(5, "Mayo"), Map.entry(6, "Junio"),
      Map.entry(7, "Julio"), Map.entry(8, "Agosto"), Map.entry(9, "Septiembre"),
      Map.entry(10, "Octubre"), Map.entry(11, "Noviembre"), Map.entry(12, "Diciembre")
  );

  @GetMapping({"/admin/rankings-reportes", "/views/admin/rankings-reportes.html"})
  public String mostrarRankings(
      @RequestParam(required = false) Integer anio,
      @RequestParam(required = false) Integer mes,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size,
      @RequestHeader(value = "X-Requested-With", required = false) String requestedWith,
      Model model) {

    List<AnioRegistradoResponse> registros = List.of();
    String error = null;
    try {
      registros = rankingService.findAniosRegistrados();
    } catch (Exception e) {
      log.error("Error obteniendo registros de años de ranking | mensaje={}", e.getMessage(), e);
      error = "503 - No se pudieron obtener los rankings debido a una falla con el servicio de incentivos.";
    }

    if (registros == null || registros.isEmpty()) {
      model.addAttribute("ranking", null);
      model.addAttribute("registros", List.of());
      model.addAttribute("mesesValidos", List.of());
      model.addAttribute("registrosJson", "[]");
      model.addAttribute("nombresMeses", NOMBRES_MESES);
      model.addAttribute("errorPeriodo", error != null
          ? "No se pudieron cargar los períodos de ranking."
          : "No hay períodos de ranking registrados en el sistema.");
      model.addAttribute("errorMensaje", error);
      if ("XMLHttpRequest".equalsIgnoreCase(requestedWith)) {
        return "admin/rankings-reportes :: rankingContentFragment";
      }
      return "admin/rankings-reportes";
    }

    AnioRegistradoResponse anioSeleccionadoObj = null;
    if (anio != null) {
      anioSeleccionadoObj = registros.stream()
          .filter(r -> r.anio().equals(anio))
          .findFirst()
          .orElse(null);
    }

    if (anioSeleccionadoObj == null) {
      anioSeleccionadoObj = registros.getFirst();
    }
    int anioFinal = anioSeleccionadoObj.anio();

    List<Integer> mesesValidos = anioSeleccionadoObj.meses() != null ? anioSeleccionadoObj.meses() : List.of();

    int mesFinal = 1;
    if (mes != null && mesesValidos.contains(mes)) {
      mesFinal = mes;
    } else if (!mesesValidos.isEmpty()) {
      mesFinal = mesesValidos.getFirst();
    }

    int paginaEfectiva = Math.max(0, page);
    int tamanoEfectivo = (size > 0 && size <= 100) ? size : 10;

    RankingResponse ranking = null;
    try {
      ranking = rankingService.findRankingByFecha(anioFinal, mesFinal, paginaEfectiva, tamanoEfectivo);
    } catch (WebClientResponseException ex) {
      if (ex.getStatusCode().value() == 404) {
        error = "No hay registros de ranking disponibles para la fecha seleccionada (" + NOMBRES_MESES.getOrDefault(mesFinal, String.valueOf(mesFinal)) + " " + anioFinal + ").";
      } else {
        log.error("Error consultando ranking por fecha | anio={} mes={} status={}", anioFinal, mesFinal, ex.getStatusCode().value(), ex);
        error = "Error al comunicarse con el servicio de incentivos (" + ex.getStatusCode().value() + ").";
      }
    } catch (Exception ex) {
      log.error("Error inesperado consultando ranking por fecha | anio={} mes={} mensaje={}", anioFinal, mesFinal, ex.getMessage(), ex);
      error = "503 - No se pudieron obtener los rankings debido a una falla con el servicio de incentivos.";
    }

    String registrosJson = "[]";
    try {
      registrosJson = objectMapper.writeValueAsString(registros);
    } catch (Exception e) {
      log.warn("No se pudieron serializar registros de ranking a JSON | mensaje={}", e.getMessage());
    }

    model.addAttribute("registros", registros);
    model.addAttribute("registrosJson", registrosJson);
    model.addAttribute("mesesValidos", mesesValidos);
    model.addAttribute("anioSeleccionado", anioFinal);
    model.addAttribute("mesSeleccionado", mesFinal);
    model.addAttribute("nombresMeses", NOMBRES_MESES);
    model.addAttribute("ranking", ranking);
    model.addAttribute("errorMensaje", error);

    if ("XMLHttpRequest".equalsIgnoreCase(requestedWith)) {
      return "admin/rankings-reportes :: rankingContentFragment";
    }

    return "admin/rankings-reportes";
  }
}