package ar.edu.utn.frba.ddsi.frontend.admin.controllers;

import ar.edu.utn.frba.ddsi.common.dto.error.ErrorResponse;
import ar.edu.utn.frba.ddsi.frontend.admin.dto.DonacionCambioEstadoForm;
import ar.edu.utn.frba.ddsi.frontend.admin.dto.DonacionHistorialViewDTO;
import ar.edu.utn.frba.ddsi.frontend.admin.dto.FiltrosHistorialDonacionesDTO;
import ar.edu.utn.frba.ddsi.frontend.admin.dto.MetricasDonacionesViewDTO;
import ar.edu.utn.frba.ddsi.frontend.admin.mappers.DonacionHistorialViewMapper;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion.CategoriaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion.DonacionUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion.FiltrosDonacionDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion.MetricasDonacionesResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.CategoriaService;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.DonacionService;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.SubcategoriaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
public class HistorialDonacionesController {

  private final DonacionService donacionService;
  private final CategoriaService categoriaService;
  private final SubcategoriaService subcategoriaService;
  private final DonacionHistorialViewMapper mapper;

  @GetMapping({"/admin/historial-donaciones", "/views/admin/historial-donaciones.html"})
  public String historialDonaciones(
      @RequestParam(required = false) String q,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
      @RequestParam(required = false) String estado,
      @RequestParam(required = false) Long idCategoria,
      @RequestParam(required = false) Long idSubcategoria,
      @RequestHeader(value = "X-Requested-With", required = false) String requestedWith,
      Model model) {

    // 1. Obtención de Donaciones Filtradas
    List<DonacionHistorialViewDTO> donacionesView;
    try {
      FiltrosDonacionDTO filtrosBackend = new FiltrosDonacionDTO(
          null,
          null,
          (estado != null && !estado.isBlank() && !"TODOS".equalsIgnoreCase(estado)) ? estado : null,
          idCategoria,
          idSubcategoria,
          null,
          null,
          desde,
          hasta,
          (q != null && !q.isBlank()) ? q : null
      );
      List<DonacionResponse> donacionesResponse = donacionService.findAllFiltered(filtrosBackend);
      donacionesView = mapper.toViewDTOList(donacionesResponse);
    } catch (Exception e) {
      log.error("Error al obtener donaciones filtradas", e);
      donacionesView = List.of();
    }

    

    // 3. Categorías y Subcategorías para el filtro
    List<CategoriaResponse> categorias;
    try {
      categorias = categoriaService.findAll();
    } catch (Exception e) {
      log.error("Error al obtener categorias", e);
      categorias = List.of();
    }

    List<SubcategoriaResponse> subcategorias;
    try {
      if (idCategoria != null) {
        subcategorias = subcategoriaService.findAllByCategoriaId(idCategoria);
      } else {
        subcategorias = subcategoriaService.findAll();
      }
    } catch (Exception e) {
      log.error("Error al obtener subcategorias", e);
      subcategorias = List.of();
    }

    // 4. Inyección al Modelo
    model.addAttribute("donaciones", donacionesView);
    
    model.addAttribute("categorias", categorias);
    model.addAttribute("subcategorias", subcategorias);
    model.addAttribute("estadosDonacion", mapper.obtenerOpcionesEstado());
    FiltrosHistorialDonacionesDTO filtrosDTO = new FiltrosHistorialDonacionesDTO(q, desde, hasta, estado, idCategoria, idSubcategoria);
    model.addAttribute("filtros", filtrosDTO);
    model.addAttribute("esPeriodoPersonalizado", filtrosDTO.esPeriodoPersonalizado());
    model.addAttribute("formCambioEstado", new DonacionCambioEstadoForm(null, null, null));

    if ("XMLHttpRequest".equalsIgnoreCase(requestedWith)) {
      return "admin/historial-donaciones :: workspaceTableFragment";
    }

    return "admin/historial-donaciones";
  }

    @GetMapping("/admin/historial-donaciones/api/metricas")
  @org.springframework.web.bind.annotation.ResponseBody
  public org.springframework.http.ResponseEntity<MetricasDonacionesViewDTO> obtenerMetricasAjax(
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
      if (desde == null) desde = LocalDate.now().minusDays(30);
      if (hasta == null) hasta = LocalDate.now();
      try {
          MetricasDonacionesResponse metricasBackend = donacionService.obtenerMetricas(desde, hasta);
          MetricasDonacionesViewDTO metricasView = mapper.toMetricasViewDTO(metricasBackend);
          return org.springframework.http.ResponseEntity.ok(metricasView);
      } catch (Exception e) {
          log.warn("No se pudieron cargar las metricas desde el backend", e);
          return org.springframework.http.ResponseEntity.status(503).build();
      }
  }

  @PostMapping("/admin/historial-donaciones/cambiar-estado")
  public String cambiarEstado(
      @Valid @ModelAttribute("formCambioEstado") DonacionCambioEstadoForm form,
      BindingResult bindingResult,
      RedirectAttributes redirectAttributes) {

    if (bindingResult.hasErrors()) {
      String mensajeValidacion = bindingResult.getAllErrors().getFirst().getDefaultMessage();
      redirectAttributes.addFlashAttribute("mensajeError", mensajeValidacion);
      return "redirect:/admin/historial-donaciones";
    }

    if ("ASIGNACION_REALIZADA".equalsIgnoreCase(form.nuevoEstado())) {
      redirectAttributes.addFlashAttribute("mensajeError",
          "El estado 'Asignación Realizada' no puede asignarse manualmente. Debe gestionarse desde el módulo de Asignaciones.");
      return "redirect:/admin/historial-donaciones";
    }

    try {
      DonacionUpdateRequest updateRequest = new DonacionUpdateRequest(form.nuevoEstado(), form.motivo(), null);
      donacionService.update(form.donacionId(), updateRequest);
      String estadoLegible = mapper.obtenerOpcionesEstado().stream()
          .filter(opt -> opt.valor().equalsIgnoreCase(form.nuevoEstado()))
          .map(ar.edu.utn.frba.ddsi.frontend.admin.dto.EstadoDonacionViewOption::label)
          .findFirst()
          .orElse(form.nuevoEstado());
      redirectAttributes.addFlashAttribute("mensajeExito",
          "El estado de la donación #" + form.donacionId() + " se actualizó con éxito a '" + estadoLegible + "'.");
    } catch (Exception e) {
      log.error("Error al actualizar estado de donacion {}", form.donacionId(), e);
      String detalleError = extraerMensajeError(e);
      redirectAttributes.addFlashAttribute("mensajeError", "No se pudo actualizar el estado: " + detalleError);
    }

    return "redirect:/admin/historial-donaciones";
  }

  private String extraerMensajeError(Exception e) {
    if (e instanceof WebClientResponseException wcre) {
      try {
        ErrorResponse err = wcre.getResponseBodyAs(ErrorResponse.class);
        if (err != null && err.message() != null && !err.message().isBlank()) {
          return err.message();
        }
      } catch (Exception ignored) {
      }
      if (wcre.getStatusCode().value() == 400) {
        return "La transición de estado solicitada no es válida para el estado actual de la donación.";
      }
      if (wcre.getStatusCode().value() == 404) {
        return "La donación indicada no fue encontrada en el sistema.";
      }
      return "Error de comunicación con el servicio de donaciones (" + wcre.getStatusCode().value() + ").";
    }
    return e.getMessage() != null ? e.getMessage() : "Ocurrió un error inesperado al procesar la solicitud.";
  }
}


