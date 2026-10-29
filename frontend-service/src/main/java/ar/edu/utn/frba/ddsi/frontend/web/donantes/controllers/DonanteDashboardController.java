package ar.edu.utn.frba.ddsi.frontend.web.donantes.controllers;

import ar.edu.utn.frba.ddsi.common.dto.pageable.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.CategoriaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.FiltrosDonacionDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaHumana.PersonaHumanaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaJuridica.PersonaJuridicaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.CategoriaService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.DonacionService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.PersonaHumanaService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.PersonaJuridicaService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.SubcategoriaService;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.donante.MetricasDonanteResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.donante.MisionEnProgresoDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.enums.TipoDonante;
import ar.edu.utn.frba.ddsi.frontend.clients.incentivos.services.DonanteService;
import ar.edu.utn.frba.ddsi.frontend.clients.notificaciones.dto.NotificacionResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.notificaciones.services.NotificacionService;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.SessionAttribute;

@Controller
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('DONANTE') and hasAnyAuthority('VER_DONACION')")
public class DonanteDashboardController {

  private final CategoriaService categoriaService;
  private final SubcategoriaService subcategoriaService;
  private final DonacionService donacionService;
  private final DonanteService donanteService;
  private final PersonaHumanaService personaHumanaService;
  private final PersonaJuridicaService personaJuridicaService;
  private final NotificacionService notificacionService;

  // CARGA INICIAL COMPLETA (Dashboard)
  @GetMapping({"/donantes/dashboard", "/views/donante/dashboard.html"})
  public String mostrarDashboard(
      @RequestParam(required = false) Long categoriaId,
      @RequestParam(required = false) Long subcategoriaId,
      @RequestParam(required = false) String estadoDonacion,
      @SessionAttribute("userId") Long userId,
      HttpSession session,
      Model model) {

    List<CategoriaResponse> categorias = categoriaService.findAll();
    Long categoriaSeleccionada = categorias.stream()
        .anyMatch(categoria -> categoriaId != null && categoriaId.equals(categoria.id())) ? categoriaId : null;
    List<SubcategoriaResponse> subcategorias = categoriaSeleccionada == null ? List.of() : subcategoriaService.findAllByCategoriaId(categoriaSeleccionada);

    int sizeDonaciones = 1;

    try {
      FiltrosDonacionDTO filtros = obtenerFiltros(estadoDonacion, categoriaId, subcategoriaId, userId);

      var donacionesPage = donacionService.findAllFiltered(filtros, 0, sizeDonaciones);

      model.addAttribute("donaciones", donacionesPage.content());
      model.addAttribute("currentDonacionesPage", 0);
      model.addAttribute("totalDonacionesPages", donacionesPage.totalPages());
      model.addAttribute("donacionesSize", sizeDonaciones);

      long entidadesAsistidas = 0;

    } catch (Exception e) {
      model.addAttribute("donaciones", List.of());
      model.addAttribute("currentDonacionesPage", 0);
      model.addAttribute("totalDonacionesPages", 1);
      model.addAttribute("errorDonaciones", "No se pudieron cargar las donaciones.");
      model.addAttribute("entidadesAsistidas", 0);
    }

    try {
      Map<Long, String> parIdTipoDonante = this.obtenerIdDonante(userId);
      Map.Entry<Long, String> entry = parIdTipoDonante.entrySet().iterator().next();

      Long donanteId = entry.getKey();
      String tipoDonante = entry.getValue();

      MetricasDonanteResponse metricas = donanteService.findMetricas(donanteId, TipoDonante.valueOf(tipoDonante));
      MisionEnProgresoDTO misionActual = metricas.misionActual();
      model.addAttribute("misionActual", misionActual);
      model.addAttribute("progresoMision", porcentajeProgreso(misionActual));
    } catch (Exception e) {
      model.addAttribute("errorMetricas", "No se pudieron cargar las métricas.");
      model.addAttribute("misionActual", null);
      model.addAttribute("progresoMision", 0);
    }

    // Verificar notificaciones pendientes para mostrar el indicador en navbar
    try {
      Map<Long, String> parIdTipoDonante = this.obtenerIdDonante(userId);
      Map.Entry<Long, String> entry = parIdTipoDonante.entrySet().iterator().next();
      String tipoDest = "HUMANA".equals(entry.getValue()) ? "DONANTE_HUMANO" : "DONANTE_JURIDICO";

      PageResponse<NotificacionResponse> notifs= notificacionService
          .findAllByDestinatario(tipoDest, entry.getKey(), "ENVIADA", 0, 1);
      boolean tieneNoLeidas = notifs.totalElements() >= 1;

      if (session != null) {
        session.setAttribute("tieneNotificacionesNoLeidas", tieneNoLeidas);
      }
      model.addAttribute("tieneNotificacionesNoLeidas", tieneNoLeidas);
    } catch (Exception e) {
      log.warn("No se pudieron verificar notificaciones para el donante {}: {}", userId, e.getMessage());
    }

    model.addAttribute("categorias", categorias);
    model.addAttribute("subcategorias", subcategorias);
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
      Model model) {

    try {
      FiltrosDonacionDTO filtros = obtenerFiltros(estadoDonacion, categoriaId, subcategoriaId, userId);

      var donacionesPage = donacionService.findAllFiltered(filtros, page, size);

      model.addAttribute("donaciones", donacionesPage.content());
      model.addAttribute("currentDonacionesPage", page);
      model.addAttribute("totalDonacionesPages", donacionesPage.totalPages());
      model.addAttribute("donacionesSize", size);

    } catch (Exception e) {
      model.addAttribute("donaciones", List.of());
      model.addAttribute("currentDonacionesPage", page);
      model.addAttribute("totalDonacionesPages", 1);
      model.addAttribute("donacionesSize", size);
      model.addAttribute("errorDonaciones", "Error al cargar donaciones.");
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

  private int porcentajeProgreso(MisionEnProgresoDTO mision) {
    if (mision == null || mision.progreso() == null) return 0;
    return Math.clamp((int) Math.round(mision.progreso() * 100), 0, 100);
  }

  private FiltrosDonacionDTO obtenerFiltros(String estadoDonacion,
                                            Long categoriaId,
                                            Long subcategoriaId,
                                            Long userId) {
    String estadoSeleccionado = estadoValido(estadoDonacion);

    Map<Long, String> parIdTipoDonante = this.obtenerIdDonante(userId);
    Map.Entry<Long, String> entry = parIdTipoDonante.entrySet().iterator().next();

    Long donanteId = entry.getKey();
    String tipoDonante = entry.getValue();

    if ("JURIDICA".equals(tipoDonante)) {
      return new FiltrosDonacionDTO(null, donanteId, estadoSeleccionado, categoriaId, subcategoriaId, null, null, null, null);
    } else {
      return new FiltrosDonacionDTO(donanteId, null, estadoSeleccionado, categoriaId, subcategoriaId, null, null, null, null);
    }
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
