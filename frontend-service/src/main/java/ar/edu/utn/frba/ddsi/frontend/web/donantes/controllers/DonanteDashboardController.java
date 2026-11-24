package ar.edu.utn.frba.ddsi.frontend.web.donantes.controllers;

import ar.edu.utn.frba.ddsi.common.dto.pageable.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.CategoriaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.FiltrosDonacionDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.CategoriaService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.DonacionService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.SubcategoriaService;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.donante.MetricasDonanteResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.enums.TipoDonante;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.services.DonanteService;
import ar.edu.utn.frba.ddsi.frontend.clients.notificaciones.dto.NotificacionResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.notificaciones.services.NotificacionService;
import jakarta.servlet.http.HttpSession;
import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Controller
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('DONANTE') and hasAnyAuthority('VER_DONACION')")
public class DonanteDashboardController {

  private final CategoriaService categoriaService;
  private final SubcategoriaService subcategoriaService;
  private final DonacionService donacionService;
  private final DonanteService donanteService;
  private final NotificacionService notificacionService;

  // CARGA INICIAL COMPLETA (Dashboard)
  @GetMapping({"/donantes/dashboard", "/views/donante/dashboard.html"})
  public String mostrarDashboard(
      @RequestParam(required = false) Long categoriaId,
      @RequestParam(required = false) Long subcategoriaId,
      @RequestParam(required = false) String estadoDonacion,
      @SessionAttribute("userId") Long userId,
      @SessionAttribute(value = "donanteId", required = false) Long donanteId,
      @SessionAttribute(value = "tipoDonante", required = false) String tipoDonante,
      HttpSession session,
      Model model) {

    if (donanteId == null || tipoDonante == null) {
      throw WebClientResponseException.create(
          HttpStatus.SERVICE_UNAVAILABLE.value(),
          "Datos de sesión de donante no disponibles",
          HttpHeaders.EMPTY,
          new byte[0],
          null
      );
    }

    boolean donacionesDisponibles = true;
    List<CategoriaResponse> categorias = List.of();
    List<SubcategoriaResponse> subcategorias = List.of();
    int sizeDonaciones = 1;

    try {
      categorias = categoriaService.findAll();
      Long categoriaSeleccionada = categorias.stream()
          .anyMatch(categoria -> categoriaId != null && categoriaId.equals(categoria.id())) ? categoriaId : null;
      subcategorias = categoriaSeleccionada == null ? List.of() : subcategoriaService.findAllByCategoriaId(categoriaSeleccionada);

      FiltrosDonacionDTO filtros = obtenerFiltros(estadoDonacion, categoriaId, subcategoriaId, donanteId, tipoDonante);

      var donacionesPage = donacionService.findAllFiltered(filtros, 0, sizeDonaciones);

      model.addAttribute("donaciones", donacionesPage.content());
      model.addAttribute("currentDonacionesPage", 0);
      model.addAttribute("totalDonacionesPages", donacionesPage.totalPages());
      model.addAttribute("donacionesSize", sizeDonaciones);
      model.addAttribute("totalDonacionesElements", donacionesPage.totalElements());
    } catch (RuntimeException e) {
      log.warn("Sección de donaciones de donante no disponible | donanteId={} mensaje={}", donanteId, e.getMessage());
      donacionesDisponibles = false;
      model.addAttribute("donaciones", List.of());
      model.addAttribute("currentDonacionesPage", 0);
      model.addAttribute("totalDonacionesPages", 1);
      model.addAttribute("donacionesSize", sizeDonaciones);
      model.addAttribute("totalDonacionesElements", 0L);
      model.addAttribute("entidadesAsistidas", 0);
    }

    model.addAttribute("donacionesDisponibles", donacionesDisponibles);

    if (donacionesDisponibles) {
      try {
        MetricasDonanteResponse metricas = donanteService.findMetricas(donanteId, TipoDonante.valueOf(tipoDonante));
        model.addAttribute("misionActual", metricas.misionActual());
        model.addAttribute("metricasDisponibles", true);
      } catch (Exception e) {
        log.warn("Métricas del donante no disponibles | donanteId={} mensaje={}", donanteId, e.getMessage());
        model.addAttribute("misionActual", null);
        model.addAttribute("metricasDisponibles", false);
      }
    }

    // Verificar notificaciones pendientes para mostrar el indicador en navbar
    try {
      String tipoDest = "HUMANA".equals(tipoDonante) ? "DONANTE_HUMANO" : "DONANTE_JURIDICO";

      PageResponse<NotificacionResponse> notifs = notificacionService
          .findAllByDestinatario(tipoDest, donanteId, "ENVIADA", 0, 1);
      boolean tieneNoLeidas = notifs.totalElements() >= 1;

      if (session != null) {
        session.setAttribute("tieneNotificacionesNoLeidas", tieneNoLeidas);
      }
      model.addAttribute("tieneNotificacionesNoLeidas", tieneNoLeidas);
    } catch (Exception e) {
      log.warn("No se pudieron verificar notificaciones de donante | userId={} mensaje={}", userId, e.getMessage());
    }

    model.addAttribute("categorias", categorias);
    model.addAttribute("subcategorias", subcategorias);
    model.addAttribute("donanteId", donanteId);
    model.addAttribute("tipoDonante", tipoDonante);
    return "donantes/dashboard";
  }

  @GetMapping("/donantes/dashboard/fragmento-donaciones")
  public String paginarDonaciones(
      @RequestParam(required = false) Long categoriaId,
      @RequestParam(required = false) Long subcategoriaId,
      @RequestParam(required = false) String estadoDonacion,
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "1") Integer size,
      @SessionAttribute("userId") Long userId,
      @SessionAttribute(value = "donanteId", required = false) Long donanteId,
      @SessionAttribute(value = "tipoDonante", required = false) String tipoDonante,
      Model model) {

    if (donanteId == null || tipoDonante == null) {
      throw WebClientResponseException.create(
          HttpStatus.SERVICE_UNAVAILABLE.value(),
          "Datos de sesión de donante no disponibles",
          HttpHeaders.EMPTY,
          new byte[0],
          null
      );
    }

    try {
      FiltrosDonacionDTO filtros = obtenerFiltros(estadoDonacion, categoriaId, subcategoriaId, donanteId, tipoDonante);

      var donacionesPage = donacionService.findAllFiltered(filtros, page, size);

      model.addAttribute("donacionesDisponibles", true);
      model.addAttribute("donaciones", donacionesPage.content());
      model.addAttribute("currentDonacionesPage", page);
      model.addAttribute("totalDonacionesPages", donacionesPage.totalPages());
      model.addAttribute("donacionesSize", size);
      model.addAttribute("totalDonacionesElements", donacionesPage.totalElements());

    } catch (RuntimeException e) {
      log.warn("Fragmento de donaciones de donante no disponible | donanteId={} mensaje={}", donanteId, e.getMessage());
      model.addAttribute("donacionesDisponibles", false);
      model.addAttribute("donaciones", List.of());
      model.addAttribute("currentDonacionesPage", page);
      model.addAttribute("totalDonacionesPages", 1);
      model.addAttribute("donacionesSize", size);
      model.addAttribute("totalDonacionesElements", 0L);
    }

    return "donantes/dashboard :: tabla-donaciones";
  }

  @GetMapping("/donantes/subcategorias")
  public String obtenerSubcategorias(@RequestParam(required = false) Long categoriaId, Model model) {
    List<SubcategoriaResponse> subcategorias = (categoriaId == null)
        ? List.of()
        : subcategoriaService.findAllByCategoriaId(categoriaId);

    model.addAttribute("categoriaId", categoriaId);
    model.addAttribute("subcategorias", subcategorias);
    model.addAttribute("subcategoriaId", null);

    // Devuelve únicamente el fragmento del desplegable de subcategorías
    return "donantes/dashboard :: selector-subcategorias";
  }

  private FiltrosDonacionDTO filtrosDonante(Long donanteHumanoId, Long donanteJuridicoId, Long categoriaId, Long subcategoriaId, String estadoDonacion) {
    return new FiltrosDonacionDTO(donanteHumanoId, donanteJuridicoId, estadoDonacion, categoriaId, subcategoriaId, null, null, null, null);
  }

  private String estadoValido(String estado) {
    if (estado == null || estado.isBlank()) return null;
    try { return EstadoDonacion.valueOf(estado).name(); } catch (IllegalArgumentException ex) { return null; }
  }

  private FiltrosDonacionDTO obtenerFiltros(String estadoDonacion,
                                            Long categoriaId,
                                            Long subcategoriaId,
                                            Long donanteId,
                                            String tipoDonante) {
    String estadoSeleccionado = estadoValido(estadoDonacion);

    if ("JURIDICA".equals(tipoDonante)) {
      return new FiltrosDonacionDTO(null, donanteId, estadoSeleccionado, categoriaId, subcategoriaId, null, null, null, null);
    } else {
      return new FiltrosDonacionDTO(donanteId, null, estadoSeleccionado, categoriaId, subcategoriaId, null, null, null, null);
    }
  }
}
