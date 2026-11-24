package ar.edu.utn.frba.ddsi.frontend.web.entidades.controllers;

import ar.edu.utn.frba.ddsi.common.dto.pageable.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.CategoriaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.DonacionUpdateRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.FiltrosDonacionDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.CategoriaService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.DonacionService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.EntidadBeneficiariaService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.SubcategoriaService;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.donacion.DonacionDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.entrega.CambioEstadoEntregaRequest;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.entrega.RegistroEstadoEntregaDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.services.EntregaService;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.services.ViajeService;
import ar.edu.utn.frba.ddsi.frontend.clients.notificaciones.dto.NotificacionResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.notificaciones.services.NotificacionService;
import ar.edu.utn.frba.ddsi.frontend.storage.AlmacenamientoService;
import ar.edu.utn.frba.ddsi.frontend.storage.CategoriaArchivo;
import ar.edu.utn.frba.ddsi.frontend.utils.ImagenesUrl;
import jakarta.servlet.http.HttpSession;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Slf4j
@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('ENTIDAD_BENEFICIARIA')")
public class EntidadBeneficiariaDashboardController {

  private static final List<String> ESTADOS_DONACION = List.of(
      "EN_DEPOSITO", "ASIGNACION_REALIZADA", "LISTA_PARA_ENTREGAR", "EN_TRASLADO",
      "ENTREGADA", "ENTREGA_FALLIDA", "VENCIDA");

  private final CategoriaService categoriaService;
  private final SubcategoriaService subcategoriaService;
  private final DonacionService donacionService;
  private final EntregaService entregaService;
  private final ViajeService viajeService;
  private final EntidadBeneficiariaService entidadService;
  private final NotificacionService notificacionService;
  private final AlmacenamientoService almacenamientoService;


  @PreAuthorize("hasRole('ENTIDAD_BENEFICIARIA') and hasAnyAuthority('VER_DONACION')")
  @GetMapping({"/entidades-beneficiarias/dashboard", "/views/entidad-beneficiaria/dashboard.html"})
  public String mostrarDashboard(
      @RequestParam(required = false) Long categoriaId,
      @RequestParam(required = false) Long subcategoriaId,
      @RequestParam(required = false) String estadoDonacion,
      @SessionAttribute("userId") Long userId,
      HttpSession session,
      Model model) {

    boolean donacionesDisponibles = true;
    List<CategoriaResponse> categorias = List.of();
    List<SubcategoriaResponse> subcategorias = List.of();
    EntidadBeneficiariaResponse entidad = null;

    try {
      // Filtros Estáticos
      categorias = categoriaService.findAll();
      Long categoriaSeleccionada = categorias.stream()
          .anyMatch(categoria -> categoriaId != null && categoriaId.equals(categoria.id())) ? categoriaId : null;
      subcategorias = categoriaSeleccionada == null ? List.of() : subcategoriaService.findAllByCategoriaId(categoriaSeleccionada);

      entidad = this.entidadService.findByUserId(userId);
    } catch (RuntimeException e) {
      log.warn("Sección de donaciones recibidas no disponible para entidad | userId={} mensaje={}", userId, e.getMessage());
      donacionesDisponibles = false;
    }

    if (donacionesDisponibles && entidad != null) {
      // Carga de tablas por defecto (Página 0)
      int sizeDonaciones = 5;
      int sizeEntregas = 5;
      cargarFragmentoDonaciones(entidad.id(), categoriaId, subcategoriaId, estadoDonacion, 0, sizeDonaciones, model);
      if (Boolean.FALSE.equals(model.getAttribute("donacionesDisponibles"))) {
        donacionesDisponibles = false;
      } else {
        cargarFragmentoEntregas(0, sizeEntregas, model, entidad.id());

        // Verificar notificaciones pendientes para mostrar el indicador en navbar
        try {
          PageResponse<NotificacionResponse> notifs = notificacionService
              .findAllByDestinatario("ENTIDAD_BENEFICIARIA", entidad.id(), "ENVIADA", 0, 1);
          boolean tieneNoLeidas = notifs.totalElements() >= 1;

          if (session != null) {
            session.setAttribute("tieneNotificacionesNoLeidas", tieneNoLeidas);
          }
          model.addAttribute("tieneNotificacionesNoLeidas", tieneNoLeidas);
        } catch (Exception e) {
          log.warn("No se pudieron verificar notificaciones de entidad | userId={} mensaje={}", userId, e.getMessage());
        }
      }
    }

    // Atributos Globales
    model.addAttribute("donacionesDisponibles", donacionesDisponibles);
    model.addAttribute("categorias", categorias);
    model.addAttribute("subcategorias", subcategorias);

    return "entidades-beneficiarias/dashboard";
  }

  // ==========================================================
  // 2. ENDPOINTS HTMX PARA FRAGMENTOS
  // ==========================================================
  @PreAuthorize("hasRole('ENTIDAD_BENEFICIARIA') and hasAnyAuthority('VER_DONACION')")
  @GetMapping("/entidades-beneficiarias/dashboard/fragmento-donaciones")
  public String paginarDonaciones(
      @RequestParam(required = false) Long categoriaId,
      @RequestParam(required = false) Long subcategoriaId,
      @RequestParam(required = false) String estadoDonacion,
      @SessionAttribute("userId") Long userId,
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "5") Integer size,
      Model model) {

    int paginaEfectiva = page != null ? Math.max(0, page) : 0;
    int tamanoEfectivo = (size != null && size > 0 && size <= 100) ? size : 5;
    try {
      EntidadBeneficiariaResponse entidad = this.entidadService.findByUserId(userId);
      String estadoSeleccionado = estadoDonacion != null && ESTADOS_DONACION.contains(estadoDonacion) ? estadoDonacion : null;
      cargarFragmentoDonaciones(entidad.id(), categoriaId, subcategoriaId, estadoSeleccionado, paginaEfectiva, tamanoEfectivo, model);
    } catch (RuntimeException ex) {
      log.warn("Fragmento de donaciones no disponible para entidad | userId={} mensaje={}", userId, ex.getMessage());
      model.addAttribute("donacionesDisponibles", false);
      model.addAttribute("donaciones", List.of());
      model.addAttribute("currentDonacionesPage", paginaEfectiva);
      model.addAttribute("totalDonacionesPages", 1);
      model.addAttribute("donacionesSize", tamanoEfectivo);
      model.addAttribute("totalDonacionesElements", 0L);
    }

    return "entidades-beneficiarias/dashboard :: tabla-donaciones";
  }

  @PreAuthorize("hasRole('ENTIDAD_BENEFICIARIA') and hasAnyAuthority('VER_ENTREGAS')")
  @GetMapping("/entidades-beneficiarias/dashboard/fragmento-entregas")
  public String paginarEntregas(
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "5") Integer size,
      @SessionAttribute("userId") Long userId,
      Model model) {

    int paginaEfectiva = page != null ? Math.max(0, page) : 0;
    int tamanoEfectivo = (size != null && size > 0 && size <= 100) ? size : 5;
    try {
      EntidadBeneficiariaResponse entidad = this.entidadService.findByUserId(userId);
      cargarFragmentoEntregas(paginaEfectiva, tamanoEfectivo, model, entidad.id());
    } catch (RuntimeException ex) {
      log.warn("Fragmento de entregas no disponible para entidad | userId={} mensaje={}", userId, ex.getMessage());
      model.addAttribute("entregasDisponibles", false);
      model.addAttribute("entregas", List.of());
      model.addAttribute("currentEntregasPage", paginaEfectiva);
      model.addAttribute("totalEntregasPages", 1);
      model.addAttribute("entregasSize", tamanoEfectivo);
      model.addAttribute("totalEntregasElements", 0L);
    }

    return "entidades-beneficiarias/dashboard :: tabla-entregas";
  }

  // ==========================================================
  // 3. LÓGICA DE CARGA AISLADA
  // ==========================================================
  private void cargarFragmentoDonaciones(
      Long entidadId,
      Long catId,
      Long subId,
      String est,
      int page,
      int size,
      Model model) {
    try {
      FiltrosDonacionDTO filtros = filtrosDonante(catId, subId, est, entidadId);
      var donacionesPage = donacionService.findAllFiltered(filtros, page, size);

      model.addAttribute("donacionesDisponibles", true);
      model.addAttribute("donaciones", donacionesPage.content());
      model.addAttribute("currentDonacionesPage", page);
      model.addAttribute("totalDonacionesPages", donacionesPage.totalPages());
      model.addAttribute("donacionesSize", size);
      model.addAttribute("totalDonacionesElements", donacionesPage.totalElements());
    } catch (RuntimeException ex) {
      log.warn("Error cargando donaciones para entidad | entidadId={} mensaje={}", entidadId, ex.getMessage());
      model.addAttribute("donacionesDisponibles", false);
      model.addAttribute("donaciones", List.of());
      model.addAttribute("currentDonacionesPage", page);
      model.addAttribute("totalDonacionesPages", 1);
      model.addAttribute("donacionesSize", size);
      model.addAttribute("totalDonacionesElements", 0L);
    }
  }

  private void cargarFragmentoEntregas(int page, int size, Model model, Long entidadId) {
    try {
      int paginaEfectiva = Math.max(0, page);
      var entregasPage = this.viajeService.findAllEntregasEnViajeByEntidadId(entidadId, paginaEfectiva, size);
      if (paginaEfectiva > 0 && entregasPage.content().isEmpty() && entregasPage.totalElements() > 0) {
        paginaEfectiva = Math.max(0, entregasPage.totalPages() - 1);
        entregasPage = this.viajeService.findAllEntregasEnViajeByEntidadId(entidadId, paginaEfectiva, size);
      }
      List<EntregaVista> entregasResponse = entregasPage.content().stream().map(this::aVista).toList();

      model.addAttribute("entregasDisponibles", true);
      model.addAttribute("entregas", entregasResponse);
      model.addAttribute("currentEntregasPage", paginaEfectiva);
      model.addAttribute("totalEntregasPages", entregasPage.totalPages());
      model.addAttribute("entregasSize", size);
      model.addAttribute("totalEntregasElements", entregasPage.totalElements());
    } catch (RuntimeException ex) {
      log.warn("Sección de entregas no disponible para entidad | entidadId={} mensaje={}", entidadId, ex.getMessage());
      model.addAttribute("entregasDisponibles", false);
      model.addAttribute("entregas", List.of());
      model.addAttribute("currentEntregasPage", page);
      model.addAttribute("totalEntregasPages", 1);
      model.addAttribute("entregasSize", size);
      model.addAttribute("totalEntregasElements", 0L);
    }
  }

  // ==========================================================
  // 4. MÉTODOS DE APOYO
  // ==========================================================
  @GetMapping("/entidades-beneficiarias/subcategorias")
  public String obtenerSubcategorias(@RequestParam(value = "categoriaId", required = false) Long categoriaId, Model model) {
    List<SubcategoriaResponse> subcategorias = (categoriaId == null)
        ? List.of()
        : subcategoriaService.findAllByCategoriaId(categoriaId);

    model.addAttribute("categoriaId", categoriaId);
    model.addAttribute("subcategorias", subcategorias);
    model.addAttribute("subcategoriaId", null);

    return "entidades-beneficiarias/dashboard :: selector-subcategorias";
  }

  @PostMapping("/entidades-beneficiarias/entregas/{id}/entregada")
  public ResponseEntity<Map<String, Object>> confirmarRecepcionEntrega(@PathVariable String id) {
    try {
      EntregaResponse entrega = entregaService.update(id, new CambioEstadoEntregaRequest("ENTREGADA", "Recepción confirmada por la entidad beneficiaria"));
      List<Long> donacionIds = entrega.donaciones() == null ? List.of() : entrega.donaciones().stream().map(DonacionDTO::id).toList();
      return ResponseEntity.ok(Map.of("mensaje", "La recepción de la entrega fue confirmada.", "estado", "ENTREGADA", "donacionIds", donacionIds));
    } catch (WebClientResponseException ex) {
      log.warn("Error al confirmar recepción de entrega | entregaId={} status={} body={}", id, ex.getStatusCode().value(), ex.getResponseBodyAsString());
      return ResponseEntity.status(ex.getStatusCode()).body(Map.<String, Object>of("mensaje", "No se pudo actualizar la entrega. Comprobá el estado antes de reintentar."));
    } catch (RuntimeException ex) {
      log.error("Error de conexión al confirmar recepción de entrega | entregaId={} mensaje={}", id, ex.getMessage(), ex);
      return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.<String, Object>of("mensaje", "No se pudo conectar con el servicio de logística. Por favor, probá de nuevo más tarde."));
    }
  }

  @PostMapping("/entidades-beneficiarias/entregas/{id}/no-recibida")
  public ResponseEntity<Map<String, Object>> informarEntregaNoRecibida(
      @PathVariable String id,
      @RequestBody(required = false) MotivoNoRecibidaRequest request) {
    String motivo = (request != null && request.motivo() != null) ? request.motivo().trim() : "";
    if (motivo.isBlank()) {
      return ResponseEntity.badRequest().body(Map.of("mensaje", "Ingresá un motivo para informar la entrega como no recibida."));
    }
    try {
      EntregaResponse entrega = entregaService.update(id, new CambioEstadoEntregaRequest("NO_RECIBIDA", motivo));
      List<Long> donacionIds = entrega.donaciones() == null ? List.of() : entrega.donaciones().stream().map(DonacionDTO::id).toList();
      return ResponseEntity.ok(Map.of(
          "mensaje", "La entrega fue informada como no recibida y sus donaciones como entrega fallida.",
          "estado", "NO_RECIBIDA",
          "donacionIds", donacionIds));
    } catch (WebClientResponseException ex) {
      log.warn("Error al informar entrega no recibida | entregaId={} status={} body={}", id, ex.getStatusCode().value(), ex.getResponseBodyAsString());
      return ResponseEntity.status(ex.getStatusCode()).body(Map.<String, Object>of("mensaje", "No se pudo actualizar la entrega. Comprobá el estado antes de reintentar."));
    } catch (RuntimeException ex) {
      log.error("Error de conexión al informar entrega no recibida | entregaId={} mensaje={}", id, ex.getMessage(), ex);
      return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.<String, Object>of("mensaje", "No se pudo conectar con el servicio de logística. Por favor, probá de nuevo más tarde."));
    }
  }

  @PreAuthorize("hasRole('ENTIDAD_BENEFICIARIA') and hasAnyAuthority('CONFIRMAR_ENTREGA')")
  @RequestMapping(value = "/entidades-beneficiarias/donaciones/{id}/foto", method = {RequestMethod.POST, RequestMethod.PATCH})
  public ResponseEntity<Map<String, Object>> cargarFotoDonacion(
      @PathVariable Long id,
      @RequestParam(value = "foto", required = false) MultipartFile foto) {
    if (foto == null || foto.isEmpty()) {
      return ResponseEntity.badRequest().body(Map.of("mensaje", "Seleccioná una imagen JPG, PNG o WebP de hasta 5 MB."));
    }

    String keyImagen;
    try {
      keyImagen = almacenamientoService.guardarImagen(foto, CategoriaArchivo.ENTREGAS);
    } catch (IllegalArgumentException ex) {
      return ResponseEntity.badRequest().body(Map.of("mensaje", ex.getMessage()));
    } catch (Exception ex) {
      log.error("Error al almacenar foto de donación | donacionId={}", id, ex);
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(Map.of("mensaje", "No se pudo guardar la imagen. Por favor, probá de nuevo."));
    }

    try {
      donacionService.update(id, new DonacionUpdateRequest(null, null, keyImagen));
      Map<String, Object> body = new LinkedHashMap<>();
      body.put("mensaje", "La foto de la donación se guardó correctamente.");
      String urlFotoNormalizada = ImagenesUrl.normalizar(keyImagen);
      if (urlFotoNormalizada != null) {
        body.put("urlFoto", urlFotoNormalizada);
      }
      return ResponseEntity.ok(body);
    } catch (WebClientResponseException ex) {
      almacenamientoService.eliminarImagen(keyImagen);
      String mensajeError;
      if (ex.getStatusCode() == HttpStatus.FORBIDDEN) {
        mensajeError = "No tenés permisos para cargar una foto en esta donación.";
      } else if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
        mensajeError = "No se encontró la donación indicada.";
      } else {
        mensajeError = "No se pudo guardar la foto. Verificá que la donación esté entregada.";
      }
      return ResponseEntity.status(ex.getStatusCode())
          .body(Map.of("mensaje", mensajeError));
    } catch (WebClientRequestException ex) {
      almacenamientoService.eliminarImagen(keyImagen);
      return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
          .body(Map.of("mensaje", "No se pudo conectar. Por favor, probá de nuevo más tarde."));
    } catch (Exception ex) {
      almacenamientoService.eliminarImagen(keyImagen);
      log.error("Error al actualizar foto de donación | donacionId={}", id, ex);
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(Map.of("mensaje", "No se pudo guardar la foto. Por favor, probá de nuevo más tarde."));
    }
  }

  private EntregaVista aVista(EntregaResponse entrega) {
    List<RegistroEstadoEntregaDTO> historial = entrega.historialRegistroEstadoEntrega();
    String estadoActual = historial == null || historial.isEmpty() ? "DESCONOCIDO" : historial.get(historial.size() - 1).estadoEntrega();
    return new EntregaVista(entrega, estadoActual);
  }

  public record EntregaVista(EntregaResponse entrega, String estadoActual) {}
  public record MotivoNoRecibidaRequest(String motivo) {}

  private FiltrosDonacionDTO filtrosDonante(Long categoriaId, Long subcategoriaId, String estadoDonacion, Long entidadId) {
    return new FiltrosDonacionDTO(null, null, estadoDonacion, categoriaId, subcategoriaId, null, entidadId, null, null);
  }
}