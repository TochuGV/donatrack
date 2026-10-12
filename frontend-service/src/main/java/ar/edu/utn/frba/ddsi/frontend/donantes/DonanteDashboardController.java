package ar.edu.utn.frba.ddsi.frontend.donantes;

import ar.edu.utn.frba.ddsi.common.dto.error.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion.CategoriaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion.FiltrosDonacionDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.necesidad.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.enums.EstadoDonacion;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.CategoriaService;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.DonacionService;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.SubcategoriaService;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.donante.MetricasDonanteResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.donante.MisionEnProgresoDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.enums.TipoDonante;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.services.DonanteService;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
@Controller
@RequiredArgsConstructor
@Slf4j
public class DonanteDashboardController {

  private static final Long DONANTE_ID_MOCK = 1L;
  private static final TipoDonante TIPO_DONANTE_MOCK = TipoDonante.HUMANA;

  private final CategoriaService categoriaService;
  private final SubcategoriaService subcategoriaService;
  private final DonacionService donacionService;
  private final DonanteService donanteService;

  // 1. CARGA INICIAL COMPLETA (Dashboard)
  @GetMapping({"/donantes/dashboard", "/views/donante/dashboard.html"})
  public String mostrarDashboard(
      @RequestParam(required = false) Long categoriaId,
      @RequestParam(required = false) Long subcategoriaId,
      @RequestParam(required = false) String estadoDonacion,
      Model model) {

    // A. Filtros Estáticos
    List<CategoriaResponse> categorias = categoriaService.findAll();
    Long categoriaSeleccionada = categorias.stream()
        .anyMatch(categoria -> categoriaId != null && categoriaId.equals(categoria.id())) ? categoriaId : null;
    List<SubcategoriaResponse> subcategorias = categoriaSeleccionada == null ? List.of() : subcategoriaService.findAllByCategoriaId(categoriaSeleccionada);
    boolean subcategoriaValida = subcategoriaId != null && subcategorias.stream().anyMatch(sub -> subcategoriaId.equals(sub.id()));
    Long subcategoriaSeleccionada = subcategoriaValida ? subcategoriaId : null;
    String estadoSeleccionado = estadoValido(estadoDonacion);
    int sizeDonaciones = 1;
    try {
      FiltrosDonacionDTO filtros = filtrosDonante(categoriaSeleccionada, subcategoriaSeleccionada, estadoSeleccionado);
      var donacionesPage = donacionService.findAllFiltered(filtros, 0, sizeDonaciones);

      model.addAttribute("donaciones", donacionesPage.content());
      model.addAttribute("currentDonacionesPage", 0);
      model.addAttribute("totalDonacionesPages", donacionesPage.totalPages());
      model.addAttribute("donacionesSize", sizeDonaciones);

      // Métricas dependientes de la página actual
      long entidadesAsistidas = 0;

    } catch (Exception e) {
      model.addAttribute("donaciones", List.of());
      model.addAttribute("currentDonacionesPage", 0);
      model.addAttribute("totalDonacionesPages", 1);
      model.addAttribute("errorDonaciones", "No se pudieron cargar las donaciones.");
      model.addAttribute("entidadesAsistidas", 0);
    }

    // C. Métricas Globales
    try {
      MetricasDonanteResponse metricas = donanteService.findMetricas(DONANTE_ID_MOCK, TIPO_DONANTE_MOCK);
      MisionEnProgresoDTO misionActual = metricas.misionActual();
      model.addAttribute("misionActual", misionActual);
      model.addAttribute("progresoMision", porcentajeProgreso(misionActual));
    } catch (Exception e) {
      model.addAttribute("errorMetricas", "No se pudieron cargar las métricas.");
      model.addAttribute("misionActual", null);
      model.addAttribute("progresoMision", 0);
    }

    model.addAttribute("categorias", categorias);
    model.addAttribute("subcategorias", subcategorias);
    return "donantes/dashboard";
  }

  // 2. ENDPOINT DE FRAGMENTO HTMX (Idéntico a Admin)
  @GetMapping("/donantes/dashboard/fragmento-donaciones")
  public String paginarDonaciones(
      @RequestParam(required = false) Long categoriaId,
      @RequestParam(required = false) Long subcategoriaId,
      @RequestParam(required = false) String estadoDonacion,
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "1") Integer size,
      Model model) {

    String estadoSeleccionado = estadoValido(estadoDonacion);
    try {
      FiltrosDonacionDTO filtros = filtrosDonante(categoriaId, subcategoriaId, estadoSeleccionado);
      var donacionesPage = donacionService.findAllFiltered(filtros, page, size);

      model.addAttribute("donaciones", donacionesPage.content());
      model.addAttribute("currentDonacionesPage", page);
      model.addAttribute("totalDonacionesPages", donacionesPage.totalPages());
      model.addAttribute("donacionesSize", size);

    } catch (Exception e) {
      model.addAttribute("donaciones", List.of());
      model.addAttribute("currentDonacionesPage", page);
      model.addAttribute("totalDonacionesPages", 1);
      model.addAttribute("errorDonaciones", "Error al cargar donaciones.");
    }

    return "donantes/dashboard :: tabla-donaciones";
  }

  // Métodos de soporte (iguales)
  @GetMapping("/donantes/subcategorias")
  @ResponseBody
  public List<SubcategoriaResponse> obtenerSubcategorias(@RequestParam Long categoriaId) {
    return subcategoriaService.findAllByCategoriaId(categoriaId);
  }
  private FiltrosDonacionDTO filtrosDonante(Long categoriaId, Long subcategoriaId, String estadoDonacion) {
    return new FiltrosDonacionDTO(DONANTE_ID_MOCK, null, estadoDonacion, categoriaId, subcategoriaId, null, null, null, null);
  }
  private String estadoValido(String estado) {
    if (estado == null || estado.isBlank()) return null;
    try { return EstadoDonacion.valueOf(estado).name(); } catch (IllegalArgumentException ex) { return null; }
  }
  private int porcentajeProgreso(MisionEnProgresoDTO mision) {
    if (mision == null || mision.progreso() == null) return 0;
    return Math.clamp((int) Math.round(mision.progreso() * 100), 0, 100);
  }
}