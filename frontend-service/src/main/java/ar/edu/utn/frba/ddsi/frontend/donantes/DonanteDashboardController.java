package ar.edu.utn.frba.ddsi.frontend.donantes;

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
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Controller
@RequiredArgsConstructor
public class DonanteDashboardController {
  private static final Long DONANTE_ID_MOCK = 1L;
  private static final TipoDonante TIPO_DONANTE_MOCK = TipoDonante.HUMANA;
  private final CategoriaService categoriaService;
  private final SubcategoriaService subcategoriaService;
  private final DonacionService donacionService;
  private final DonanteService donanteService;

  @GetMapping({"/donantes/dashboard", "/views/donante/dashboard.html"})
  String mostrarDashboard(
      @RequestParam(required = false) Long categoriaId,
      @RequestParam(required = false) Long subcategoriaId,
      @RequestParam(required = false) String estadoDonacion,
      Model model) {
    List<CategoriaResponse> categorias = categoriaService.findAll();
    Long categoriaSeleccionada = categorias.stream()
        .anyMatch(categoria -> categoriaId != null && categoriaId.equals(categoria.id()))
        ? categoriaId
        : null;
    List<SubcategoriaResponse> subcategorias = categoriaSeleccionada == null
        ? List.of()
        : subcategoriaService.findAllByCategoriaId(categoriaSeleccionada);
    boolean subcategoriaValida = subcategoriaId != null
        && subcategorias.stream().anyMatch(subcategoria -> subcategoriaId.equals(subcategoria.id()));
    Long subcategoriaSeleccionada = subcategoriaValida ? subcategoriaId : null;
    String estadoSeleccionado = estadoValido(estadoDonacion);

    List<DonacionResponse> donacionesDelDonante;
    String errorDonaciones = null;
    try {
      donacionesDelDonante = donacionService.findAllFiltered(filtrosDonante(null, null, null));
    } catch (WebClientResponseException | WebClientRequestException ex) {
      donacionesDelDonante = List.of();
      errorDonaciones = "No se pudieron cargar las donaciones. Intente nuevamente más tarde.";
    }

    boolean hayFiltros = categoriaSeleccionada != null || estadoSeleccionado != null;
    List<DonacionResponse> donaciones = donacionesDelDonante;
    if (hayFiltros && errorDonaciones == null) {
      try {
        donaciones = donacionService.findAllFiltered(filtrosDonante(
            categoriaSeleccionada, subcategoriaSeleccionada, estadoSeleccionado));
      } catch (WebClientResponseException | WebClientRequestException ex) {
        donaciones = List.of();
        errorDonaciones = "No se pudieron filtrar las donaciones. Intente nuevamente más tarde.";
      }
    }

    MetricasDonanteResponse metricas = null;
    String errorMetricas = null;
    try {
      metricas = donanteService.findMetricas(DONANTE_ID_MOCK, TIPO_DONANTE_MOCK);
    } catch (WebClientResponseException | WebClientRequestException ex) {
      errorMetricas = "No se pudieron cargar las métricas del donante.";
    }
    MisionEnProgresoDTO misionActual = metricas == null ? null : metricas.misionActual();
    int progresoMision = porcentajeProgreso(misionActual);
    long entidadesAsistidas = donacionesDelDonante.stream()
        .map(DonacionResponse::entidadBeneficiaria)
        .filter(Objects::nonNull)
        .map(EntidadBeneficiariaDTO::id)
        .filter(Objects::nonNull)
        .distinct()
        .count();

    model.addAttribute("categorias", categorias);
    model.addAttribute("subcategorias", subcategorias);
    model.addAttribute("categoriaId", categoriaSeleccionada);
    model.addAttribute("subcategoriaId", subcategoriaSeleccionada);
    model.addAttribute("estadoDonacion", estadoSeleccionado);
    model.addAttribute("donaciones", donaciones);
    model.addAttribute("totalDonaciones", donacionesDelDonante.size());
    model.addAttribute("entidadesAsistidas", entidadesAsistidas);
    model.addAttribute("misionActual", misionActual);
    model.addAttribute("progresoMision", progresoMision);
    model.addAttribute("errorDonaciones", errorDonaciones);
    model.addAttribute("errorMetricas", errorMetricas);
    return "donantes/dashboard";
  }

  @GetMapping("/donantes/subcategorias")
  @ResponseBody
  List<SubcategoriaResponse> obtenerSubcategorias(@RequestParam Long categoriaId) {
    return subcategoriaService.findAllByCategoriaId(categoriaId);
  }

  @GetMapping({"/donantes/mapa-seguimiento", "/views/donante/mapa-seguimiento.html"})
  String mostrarMapaSeguimiento() {
    return "donantes/mapa-seguimiento";
  }

  private FiltrosDonacionDTO filtrosDonante(
      Long categoriaId, Long subcategoriaId, String estadoDonacion) {
    return new FiltrosDonacionDTO(
        DONANTE_ID_MOCK, null, estadoDonacion, categoriaId, subcategoriaId, null, null, null, null);
  }

  private String estadoValido(String estado) {
    if (estado == null || estado.isBlank()) return null;
    try {
      return EstadoDonacion.valueOf(estado).name();
    } catch (IllegalArgumentException ex) {
      return null;
    }
  }

  private int porcentajeProgreso(MisionEnProgresoDTO mision) {
    if (mision == null || mision.progreso() == null) return 0;
    return Math.clamp((int) Math.round(mision.progreso() * 100), 0, 100);
  }
}



