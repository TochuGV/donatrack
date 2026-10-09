package ar.edu.utn.frba.ddsi.frontend.entidades;

import ar.edu.utn.frba.ddsi.common.dto.error.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion.DonacionUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion.FiltrosDonacionDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.CategoriaService;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.DonacionService;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.SubcategoriaService;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.donacion.DonacionDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.entrega.CambioEstadoEntregaRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.entrega.RegistroEstadoEntregaDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.services.EntregaService;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequiredArgsConstructor
public class EntidadBeneficiariaDashboardController {
  private static final Long ENTIDAD_ID_MOCK = 1L;
  private static final String VISTA_DASHBOARD = "entidades-beneficiarias/dashboard";
  private static final List<String> ESTADOS_DONACION = List.of(
      "EN_DEPOSITO", "ASIGNACION_REALIZADA", "LISTA_PARA_ENTREGAR", "EN_TRASLADO",
      "ENTREGADA", "ENTREGA_FALLIDA", "VENCIDA");

  private final CategoriaService categoriaService;
  private final SubcategoriaService subcategoriaService;
  private final DonacionService donacionService;
  private final EntregaService entregaService;
  @GetMapping({"/entidades-beneficiarias/dashboard", "/views/entidad-beneficiaria/dashboard.html"})
  String mostrarDashboard(
      @RequestParam(required = false) Long categoriaId,
      @RequestParam(required = false) Long subcategoriaId,
      @RequestParam(required = false) String estadoDonacion,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "1") int size,
      Model model) {

    var categorias = categoriaService.findAll();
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

    String estadoSeleccionado = estadoDonacion != null && ESTADOS_DONACION.contains(estadoDonacion)
        ? estadoDonacion
        : null;

    // 1. Invocación paginada al servicio
    PageResponse<DonacionResponse> paginaDonaciones = donacionService.findAllFiltered(
        new FiltrosDonacionDTO(
            null, null, estadoSeleccionado, categoriaSeleccionada,
            subcategoriaValida ? subcategoriaSeleccionada : null,
            null,  ENTIDAD_ID_MOCK, null, null),
        page,
        size
    );

    List<EntregaVista> entregas;
    String errorEntregas = null;
    try {
      entregas = entregaService.findAll().stream().map(this::aVista).toList();
    } catch (WebClientResponseException | WebClientRequestException ex) {
      entregas = List.of();
      errorEntregas = "No se pudieron cargar las entregas. Intente nuevamente más tarde.";
    }

    model.addAttribute("categorias", categorias);
    model.addAttribute("subcategorias", subcategorias);
    model.addAttribute("categoriaId", categoriaSeleccionada);
    model.addAttribute("subcategoriaId", subcategoriaSeleccionada);
    model.addAttribute("estadoDonacion", estadoSeleccionado);

    // 2. Atributos para la vista y el paginador
    model.addAttribute("pagina", paginaDonaciones);
    model.addAttribute("donaciones", paginaDonaciones != null ? paginaDonaciones.content() : List.of());

    model.addAttribute("entregas", entregas);
    model.addAttribute("errorEntregas", errorEntregas);

    return VISTA_DASHBOARD;
  }
  @GetMapping("/entidades-beneficiarias/subcategorias")
  @ResponseBody
  List<SubcategoriaResponse> obtenerSubcategorias(@RequestParam Long categoriaId) {
    return subcategoriaService.findAllByCategoriaId(categoriaId);
  }

  @PostMapping("/entidades-beneficiarias/entregas/{id}/entregada")
  ResponseEntity<Map<String, Object>> confirmarRecepcionEntrega(@PathVariable String id) {
    try {
      EntregaResponse entrega = entregaService.update(id, new CambioEstadoEntregaRequest(
          "ENTREGADA", "Recepción confirmada por la entidad beneficiaria"));
      List<Long> donacionIds = entrega.donaciones() == null
          ? List.of()
          : entrega.donaciones().stream().map(DonacionDTO::id).toList();
      return ResponseEntity.ok(Map.of(
          "mensaje", "La recepción de la entrega fue confirmada.",
          "estado", "ENTREGADA",
          "donacionIds", donacionIds));
    } catch (WebClientResponseException ex) {
      String mensaje = "No se pudo actualizar la entrega. Compruebe su estado antes de reintentar.";
      return ResponseEntity.status(ex.getStatusCode()).body(Map.<String, Object>of("mensaje", mensaje));
    } catch (WebClientRequestException ex) {
      return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
          .body(Map.<String, Object>of(
              "mensaje", "No se pudo conectar con el servicio de logística. Intente nuevamente más tarde."));
    }
  }

  @PatchMapping("/entidades-beneficiarias/donaciones/{id}/foto")
  ResponseEntity<Map<String, Object>> cargarFotoDonacion(
      @PathVariable Long id, @RequestBody UrlFotoRequest request) {
    String urlFoto = request.urlFoto();
    if (urlFoto == null || urlFoto.isBlank() || urlFoto.length() > 100) {
      return ResponseEntity.badRequest().body(Map.of(
          "mensaje", "Ingrese una URL de foto válida de hasta 100 caracteres."));
    }

    try {
      donacionService.update(id, new DonacionUpdateRequest(null, null, urlFoto));
      return ResponseEntity.ok(Map.of("mensaje", "La URL de la foto fue guardada."));
    } catch (WebClientResponseException ex) {
      return ResponseEntity.status(ex.getStatusCode()).body(Map.of(
          "mensaje", "No se pudo guardar la foto. Verifique que la donación esté entregada."));
    } catch (WebClientRequestException ex) {
      return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
          "mensaje", "No se pudo conectar con el servicio de donaciones. Intente nuevamente más tarde."));
    }
  }

  private EntregaVista aVista(EntregaResponse entrega) {
    List<RegistroEstadoEntregaDTO> historial = entrega.historialRegistroEstadoEntrega();
    String estadoActual = historial == null || historial.isEmpty()
        ? "DESCONOCIDO"
        : historial.get(historial.size() - 1).estadoEntrega();
    return new EntregaVista(entrega, estadoActual);
  }

  public record EntregaVista(EntregaResponse entrega, String estadoActual) {}

  public record UrlFotoRequest(String urlFoto) {}
}
