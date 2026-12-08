package ar.edu.utn.frba.ddsi.frontend.web.admin.controllers;

import ar.edu.utn.frba.ddsi.common.dto.error.ErrorResponse;
import ar.edu.utn.frba.ddsi.common.dto.pageable.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.CategoriaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.DonacionUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.FiltrosDonacionDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.MetricasDonacionesResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.CategoriaService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.DonacionService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.SubcategoriaService;
import ar.edu.utn.frba.ddsi.frontend.clients.notificaciones.dto.NotificacionResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.notificaciones.services.NotificacionService;
import ar.edu.utn.frba.ddsi.frontend.web.admin.dto.DonacionCambioEstadoForm;
import ar.edu.utn.frba.ddsi.frontend.web.admin.dto.DonacionHistorialViewDTO;
import ar.edu.utn.frba.ddsi.frontend.web.admin.dto.EstadoDonacionVista;
import ar.edu.utn.frba.ddsi.frontend.web.admin.dto.FiltrosHistorialDonacionesDTO;
import ar.edu.utn.frba.ddsi.frontend.web.admin.dto.MetricasDonacionesViewDTO;
import ar.edu.utn.frba.ddsi.frontend.web.admin.mappers.DonacionHistorialViewMapper;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Slf4j
@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class HistorialDonacionesController {

  private final DonacionService donacionService;
  private final CategoriaService categoriaService;
  private final SubcategoriaService subcategoriaService;
  private final DonacionHistorialViewMapper mapper;
  private final NotificacionService notificacionService;

  @PreAuthorize("hasRole('ADMIN') and hasAnyAuthority('VER_DONACION')")
  @GetMapping({"/admin/historial-donaciones", "/views/admin/historial-donaciones.html"})
  public String historialDonaciones(
      @RequestParam(required = false) String q,
      @RequestParam(required = false) String preset,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
      @RequestParam(required = false) String estado,
      @RequestParam(required = false) Long idCategoria,
      @RequestParam(required = false) Long idSubcategoria,
      @RequestParam(name = "page", defaultValue = "0") int page,
      @RequestParam(name = "size", defaultValue = "10") int size,
      @RequestHeader(value = "X-Requested-With", required = false) String requestedWith,
      @SessionAttribute(value = "userId", required = false) Long userId,
      HttpSession session,
      HttpServletResponse response,
      Model model) {

    if (response != null) {
      response.addHeader("Vary", "X-Requested-With");
    }

    int paginaEfectiva = Math.max(0, page);
    int tamanoEfectivo = (size > 0 && size <= 100) ? size : 10;

    RangoFechasResult rango = resolverRangoFechas(preset, desde, hasta);
    LocalDate fechaDesdeEfectiva = rango.desde();
    LocalDate fechaHastaEfectiva = rango.hasta();

    // Obtención de Donaciones Filtradas
    boolean donacionesDisponibles = true;
    List<DonacionHistorialViewDTO> donacionesView;
    PageResponse<DonacionResponse> paginaBackend;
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
      paginaBackend = donacionService.findAllFiltered(filtrosBackend, paginaEfectiva, tamanoEfectivo);
      if (paginaBackend != null && paginaBackend.content() != null) {
        donacionesView = mapper.toViewDTOList(paginaBackend.content());
      } else {
        donacionesView = List.of();
        paginaBackend = new PageResponse<>(List.of(), paginaEfectiva, tamanoEfectivo, 0, 0L, true, true);
      }
    } catch (RuntimeException e) {
      log.warn("Sección de historial de donaciones no disponible | mensaje={}", e.getMessage());
      donacionesDisponibles = false;
      donacionesView = List.of();
      paginaBackend = new PageResponse<>(List.of(), paginaEfectiva, tamanoEfectivo, 0, 0L, true, true);
    }

    // Categorías y Subcategorías para el filtro (solo si el servicio de donaciones está disponible)
    List<CategoriaResponse> categorias = List.of();
    List<SubcategoriaResponse> subcategorias = List.of();
    if (donacionesDisponibles) {
      try {
        categorias = categoriaService.findAll();
      } catch (Exception e) {
        log.error("Error obteniendo categorías desde backend | mensaje={}", e.getMessage(), e);
      }

      try {
        subcategorias = subcategoriaService.findAll();
      } catch (Exception e) {
        log.error("Error obteniendo subcategorías desde backend | mensaje={}", e.getMessage(), e);
      }
    }

    model.addAttribute("donacionesDisponibles", donacionesDisponibles);

    // Verificar notificaciones pendientes para mostrar el indicador en navbar
    try {
      Long adminId = userId != null ? userId : 2L;

      PageResponse<NotificacionResponse> notifs = notificacionService.findAllByDestinatario("ADMINISTRADOR", adminId, "ENVIADA", 0, 1);
      boolean tieneNoLeidas = notifs.totalElements() >= 1;

      if (session != null) {
        session.setAttribute("tieneNotificacionesNoLeidas", tieneNoLeidas);
      }
      model.addAttribute("tieneNotificacionesNoLeidas", tieneNoLeidas);
    } catch (Exception e) {
      log.warn("No se pudieron verificar notificaciones de administrador | mensaje={}", e.getMessage());
    }

    // Inyección al Modelo
    int totalPaginas = paginaBackend.totalPages();
    long totalElementos = paginaBackend.totalElements();
    int paginaActual = totalPaginas > 0 ? (paginaBackend.number() + 1) : 1;
    int inicioPagina = Math.max(1, paginaActual - 2);
    int finPagina = Math.min(Math.max(1, totalPaginas), paginaActual + 2);

    model.addAttribute("donaciones", donacionesView);
    model.addAttribute("pagina", paginaBackend);
    model.addAttribute("paginaActual", paginaActual);
    model.addAttribute("totalPaginas", totalPaginas);
    model.addAttribute("totalElementos", totalElementos);
    model.addAttribute("tamanoPagina", tamanoEfectivo);
    model.addAttribute("inicioPagina", inicioPagina);
    model.addAttribute("finPagina", finPagina);

    model.addAttribute("categorias", categorias);
    model.addAttribute("subcategorias", subcategorias);
    model.addAttribute("estadosDonacion", mapper.obtenerOpcionesEstado());
    FiltrosHistorialDonacionesDTO filtrosDTO = new FiltrosHistorialDonacionesDTO(
        q,
        rango.esPersonalizado() ? fechaDesdeEfectiva : null,
        rango.esPersonalizado() ? fechaHastaEfectiva : null,
        estado,
        idCategoria,
        idSubcategoria,
        rango.preset(),
        rango.esPersonalizado()
    );
    model.addAttribute("filtros", filtrosDTO);
    model.addAttribute("esPeriodoPersonalizado", rango.esPersonalizado());
    model.addAttribute("formCambioEstado", new DonacionCambioEstadoForm(null, null, null, null));

    if ("XMLHttpRequest".equalsIgnoreCase(requestedWith)) {
      return "admin/historial-donaciones :: workspaceTableFragment";
    }

    return "admin/historial-donaciones";
  }


  @GetMapping("/admin/historial-donaciones/api/metricas")
  @ResponseBody
  public ResponseEntity<MetricasDonacionesViewDTO> obtenerMetricasAjax(
      @RequestParam(required = false) String preset,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
    RangoFechasResult rango = resolverRangoFechas(preset, desde, hasta);
    try {
      MetricasDonacionesResponse metricasBackend = donacionService.obtenerMetricas(rango.desde(), rango.hasta());
      MetricasDonacionesViewDTO metricasView = mapper.toMetricasViewDTO(metricasBackend);
      return ResponseEntity.ok(metricasView);
    } catch (Exception e) {
      log.warn("No se pudieron cargar métricas de donaciones desde backend | mensaje={}", e.getMessage());
      return ResponseEntity.status(503).build();
    }
  }

  @PreAuthorize("hasRole('ADMIN') and hasAnyAuthority('EDITAR_DONACION')")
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
      log.error("Error actualizando estado de donación | donacionId={} mensaje={}", form.donacionId(), e.getMessage(), e);
      String detalleError = extraerMensajeError(e);
      redirectAttributes.addFlashAttribute("mensajeError", "No se pudo actualizar el estado: " + detalleError);
    }

    return redirectDestino;
  }

  private record RangoFechasResult(LocalDate desde, LocalDate hasta, String preset, boolean esPersonalizado) {}

  private RangoFechasResult resolverRangoFechas(String preset, LocalDate desde, LocalDate hasta) {
    LocalDate hoy = LocalDate.now();

    if (preset != null && !preset.isBlank()) {
      return switch (preset.trim().toLowerCase(Locale.ROOT)) {
        case "hoy" -> new RangoFechasResult(hoy, hoy, "hoy", false);
        case "7d" -> new RangoFechasResult(hoy.minusDays(7), hoy, "7d", false);
        case "mes" -> new RangoFechasResult(hoy.withDayOfMonth(1), hoy, "mes", false);
        case "custom" -> {
          LocalDate d = desde != null ? desde : hoy.minusDays(30);
          LocalDate h = hasta != null ? hasta : hoy;
          yield new RangoFechasResult(d, h, "custom", true);
        }
        default -> new RangoFechasResult(hoy.minusDays(30), hoy, "30d", false);
      };
    }

    if (desde != null || hasta != null) {
      LocalDate d = desde != null ? desde : hoy.minusDays(30);
      LocalDate h = hasta != null ? hasta : hoy;
      return new RangoFechasResult(d, h, "custom", true);
    }

    return new RangoFechasResult(hoy.minusDays(30), hoy, "30d", false);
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
      } catch (Exception ex) {
        log.trace("No se pudo deserializar ErrorResponse | mensaje={}", ex.getMessage());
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
