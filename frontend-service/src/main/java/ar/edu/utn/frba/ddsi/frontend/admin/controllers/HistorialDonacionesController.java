package ar.edu.utn.frba.ddsi.frontend.admin.controllers;

import ar.edu.utn.frba.ddsi.common.dto.error.ErrorResponse;
import ar.edu.utn.frba.ddsi.frontend.admin.dto.DonacionCambioEstadoForm;
import ar.edu.utn.frba.ddsi.frontend.admin.dto.DonacionHistorialViewDTO;
import ar.edu.utn.frba.ddsi.frontend.admin.dto.EstadoDonacionVista;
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
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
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
      HttpServletResponse response,
      Model model) {

    if (response != null) {
      response.addHeader("Vary", "X-Requested-With");
    }

    LocalDate fechaDesdeEfectiva = resolverFechaDesde(desde);
    LocalDate fechaHastaEfectiva = resolverFechaHasta(hasta);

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
          fechaDesdeEfectiva,
          fechaHastaEfectiva,
          (q != null && !q.isBlank()) ? q : null
      );
      List<DonacionResponse> donacionesResponse = donacionService.findAllFiltered(filtrosBackend);
      donacionesView = mapper.toViewDTOList(donacionesResponse);
    } catch (Exception e) {
      log.error("Error al obtener donaciones filtradas desde el backend", e);
      donacionesView = List.of();
      model.addAttribute("errorCarga", "No se pudieron obtener las donaciones debido a una falla en el servicio backend.");
    }

    // 2. Categorías y Subcategorías para el filtro (enviamos todas para permitir filtrado dinámico en cliente)
    List<CategoriaResponse> categorias;
    try {
      categorias = categoriaService.findAll();
    } catch (Exception e) {
      log.error("Error al obtener categorias", e);
      categorias = List.of();
    }

    List<SubcategoriaResponse> subcategorias;
    try {
      subcategorias = subcategoriaService.findAll();
    } catch (Exception e) {
      log.error("Error al obtener subcategorias", e);
      subcategorias = List.of();
    }

    // 3. Inyección al Modelo
    model.addAttribute("donaciones", donacionesView);
    model.addAttribute("categorias", categorias);
    model.addAttribute("subcategorias", subcategorias);
    model.addAttribute("estadosDonacion", mapper.obtenerOpcionesEstado());
    FiltrosHistorialDonacionesDTO filtrosDTO = new FiltrosHistorialDonacionesDTO(
        q, fechaDesdeEfectiva, fechaHastaEfectiva, estado, idCategoria, idSubcategoria);
    model.addAttribute("filtros", filtrosDTO);
    model.addAttribute("esPeriodoPersonalizado", filtrosDTO.esPeriodoPersonalizado());
    model.addAttribute("formCambioEstado", new DonacionCambioEstadoForm(null, null, null, null));

    if ("XMLHttpRequest".equalsIgnoreCase(requestedWith)) {
      return "admin/historial-donaciones :: workspaceTableFragment";
    }

    return "admin/historial-donaciones";
  }

  @GetMapping("/admin/historial-donaciones/api/metricas")
  @ResponseBody
  public ResponseEntity<MetricasDonacionesViewDTO> obtenerMetricasAjax(
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
    LocalDate fechaDesdeEfectiva = resolverFechaDesde(desde);
    LocalDate fechaHastaEfectiva = resolverFechaHasta(hasta);
    try {
      MetricasDonacionesResponse metricasBackend = donacionService.obtenerMetricas(fechaDesdeEfectiva, fechaHastaEfectiva);
      MetricasDonacionesViewDTO metricasView = mapper.toMetricasViewDTO(metricasBackend);
      return ResponseEntity.ok(metricasView);
    } catch (Exception e) {
      log.warn("No se pudieron cargar las metricas desde el backend", e);
      return ResponseEntity.status(503).build();
    }
  }

  @PostMapping("/admin/historial-donaciones/cambiar-estado")
  public String cambiarEstado(
      @Valid @ModelAttribute("formCambioEstado") DonacionCambioEstadoForm form,
      BindingResult bindingResult,
      RedirectAttributes redirectAttributes) {

    String redirectDestino = resolverRedirect(form.returnUrl());

    if (bindingResult.hasErrors()) {
      String mensajeValidacion = bindingResult.getAllErrors().getFirst().getDefaultMessage();
      redirectAttributes.addFlashAttribute("mensajeError", mensajeValidacion);
      return redirectDestino;
    }

    EstadoDonacionVista vista = EstadoDonacionVista.desdeString(form.nuevoEstado());
    if (vista != null && !vista.isSeleccionableManual()) {
      redirectAttributes.addFlashAttribute("mensajeError",
          "El estado '" + vista.getLabel() + "' no puede asignarse manualmente. Debe gestionarse desde su módulo correspondiente.");
      return redirectDestino;
    }

    if (("ENTREGA_FALLIDA".equalsIgnoreCase(form.nuevoEstado()) || "VENCIDA".equalsIgnoreCase(form.nuevoEstado()))
        && (form.motivo() == null || form.motivo().trim().isBlank())) {
      redirectAttributes.addFlashAttribute("mensajeError",
          "Debe especificar un motivo justificatorio para registrar el estado '" + (vista != null ? vista.getLabel() : form.nuevoEstado()) + "'.");
      return redirectDestino;
    }

    try {
      DonacionUpdateRequest updateRequest = new DonacionUpdateRequest(form.nuevoEstado(), form.motivo(), null);
      donacionService.update(form.donacionId(), updateRequest);
      String estadoLegible = vista != null ? vista.getLabel() : form.nuevoEstado();
      redirectAttributes.addFlashAttribute("mensajeExito",
          "El estado de la donación #" + form.donacionId() + " se actualizó con éxito a '" + estadoLegible + "'.");
    } catch (Exception e) {
      log.error("Error al actualizar estado de donacion {}", form.donacionId(), e);
      String detalleError = extraerMensajeError(e);
      redirectAttributes.addFlashAttribute("mensajeError", "No se pudo actualizar el estado: " + detalleError);
    }

    return redirectDestino;
  }

  private LocalDate resolverFechaDesde(LocalDate desde) {
    return desde != null ? desde : LocalDate.now().minusDays(30);
  }

  private LocalDate resolverFechaHasta(LocalDate hasta) {
    return hasta != null ? hasta : LocalDate.now();
  }

  private String resolverRedirect(String returnUrl) {
    if (returnUrl != null && !returnUrl.isBlank() && returnUrl.startsWith("/admin/historial-donaciones")) {
      return "redirect:" + returnUrl;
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
        log.trace("No se pudo deserializar el cuerpo del error como ErrorResponse: {}", ignored.getMessage());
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
