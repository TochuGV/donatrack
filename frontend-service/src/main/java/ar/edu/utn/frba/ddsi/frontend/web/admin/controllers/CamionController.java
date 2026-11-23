package ar.edu.utn.frba.ddsi.frontend.web.admin.controllers;

import ar.edu.utn.frba.ddsi.frontend.web.admin.mappers.CamionViewMapper;
import ar.edu.utn.frba.ddsi.frontend.web.admin.mappers.RutaViewMapper;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.camion.CamionAltaForm;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.camion.CamionEdicionForm;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.camion.CamionResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.camion.MetricasFlotaDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.entrega.RegistroEstadoEntregaDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.ruta.MetricasRutasResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.ruta.RutaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.services.CamionService;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.services.EntregaService;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.services.RutaService;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.services.ViajeService;
import jakarta.validation.Valid;
import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import ar.edu.utn.frba.ddsi.common.dto.error.ErrorResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class CamionController {

  private static final int DEFAULT_SIZE_CAMIONES = 10;
  private static final int DEFAULT_SIZE_RUTAS = 10;
  private static final int DEFAULT_SIZE_SOLICITUDES = 5;
  private static final int DEFAULT_SIZE_VIAJES = 5;
  private static final int DEFAULT_SIZE_ENTREGAS_NO_RECIBIDAS = 5;

  private final CamionService camionService;
  private final RutaService rutaService;
  private final ViajeService viajeService;
  private final EntregaService entregaService;
  private final RutaViewMapper rutaViewMapper;
  private final CamionViewMapper camionViewMapper;

  // 1. CARGA INICIAL COMPLETA (Dashboard)
  @GetMapping({"/logistica/camiones", "/admin/gestion-camiones"})
  public String dashboardLogistica(Model model) {
    try {
      model.addAttribute("metricasFlota", this.camionViewMapper.toMetricasFlotaDTO(camionService.obtenerMetricas()));
      model.addAttribute("metricasRutas", rutaService.obtenerMetricasRutas());

      int sizeCamiones = DEFAULT_SIZE_CAMIONES;
      var camionesPage = camionService.findAll(0, sizeCamiones);
      Map<String, RutaResponse> rutasPorCamionId = obtenerRutasPorCamionId(camionesPage.content());
      model.addAttribute("camiones", this.camionViewMapper.toViewList(camionesPage.content(), rutasPorCamionId));
      model.addAttribute("currentCamionesPage", 0);
      model.addAttribute("totalCamionesPages", camionesPage.totalPages());
      model.addAttribute("camionesSize", sizeCamiones);
      model.addAttribute("totalCamionesElements", camionesPage.totalElements());

      // Cargar Página 0 de Rutas
      int sizeRutas = DEFAULT_SIZE_RUTAS;
      var rutasPage = rutaService.findAll(0, sizeRutas);
      model.addAttribute("rutas", rutaViewMapper.toViewList(rutasPage.content()));
      model.addAttribute("currentRutasPage", 0);
      model.addAttribute("totalRutasPages", rutasPage.totalPages());
      model.addAttribute("rutasSize", sizeRutas);
      model.addAttribute("totalRutasElements", rutasPage.totalElements());

      int sizeSolicitudes = DEFAULT_SIZE_SOLICITUDES;
      var solicitudesPage = rutaService.findAllRequestPendientes(0, sizeSolicitudes);
      model.addAttribute("solicitudes", rutaViewMapper.toSolicitudViewList(solicitudesPage.content()));
      model.addAttribute("currentSolicitudesPage", 0);
      model.addAttribute("totalSolicitudesPages", solicitudesPage.totalPages());
      model.addAttribute("solicitudesSize", sizeSolicitudes);
      model.addAttribute("totalSolicitudesElements", solicitudesPage.totalElements());

      cargarEntregasNoRecibidas(0, DEFAULT_SIZE_ENTREGAS_NO_RECIBIDAS, model);

    } catch (Exception e) {
      log.error("Error obteniendo información de logística | mensaje={}", e.getMessage(), e);
      model.addAttribute("mensajeError", "503 - No se pudo sincronizar la información con el servicio de logística: ");
      cargarAtributosVaciosPorDefecto(model); // Método de soporte para limpiar el código
    }

    model.addAttribute("viajesUrl", "/api/mapa-viajes?page=0&size=50");
    try {
      int sizeViajes = DEFAULT_SIZE_VIAJES;
      var viajesPage = viajeService.findAll(true, null, null, null, 0, sizeViajes);

      model.addAttribute("viajes", viajesPage.content());
      model.addAttribute("currentViajesPage", 0);
      model.addAttribute("totalViajesPages", viajesPage.totalPages());
      model.addAttribute("viajesSize", sizeViajes);
      model.addAttribute("totalViajesElements", viajesPage.totalElements());
    } catch (WebClientResponseException | WebClientRequestException e) {
      log.warn("No se pudieron cargar viajes activos para mapa admin | mensaje={}", e.getMessage());
      model.addAttribute("viajes", List.of());
      model.addAttribute("currentViajesPage", 0);
      model.addAttribute("totalViajesPages", 1);
      model.addAttribute("viajesSize", DEFAULT_SIZE_VIAJES);
      model.addAttribute("totalViajesElements", 0L);
      model.addAttribute("errorMapa", "No se pudieron cargar los viajes activos para el mapa.");
    }

    return "admin/gestion-camiones";
  }

  // 2. ENDPOINTS DE FRAGMENTOS PARA PAGINACIÓN ASÍNCRONA

  @GetMapping({"/logistica/viajes/fragmento-viajes", "/admin/gestion-camiones/fragmento-viajes"})
  public String paginarViajes(
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "5") Integer size,
      Model model) {

    int paginaEfectiva = sanitizarPagina(page);
    int tamanoEfectivo = sanitizarTamano(size, DEFAULT_SIZE_VIAJES);
    var viajesPage = viajeService.findAll(true, null, null, null, paginaEfectiva, tamanoEfectivo);

    model.addAttribute("viajes", viajesPage.content());
    model.addAttribute("currentViajesPage", paginaEfectiva);
    model.addAttribute("totalViajesPages", viajesPage.totalPages());
    model.addAttribute("viajesSize", tamanoEfectivo);
    model.addAttribute("totalViajesElements", viajesPage.totalElements());

    return "admin/gestion-camiones :: tabla-viajes";
  }

  @GetMapping({"/logistica/camiones/fragmento-camiones", "/admin/gestion-camiones/fragmento-camiones"})
  public String paginarCamiones(
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "10") Integer size,
      Model model) {
    int paginaEfectiva = sanitizarPagina(page);
    int tamanoEfectivo = sanitizarTamano(size, DEFAULT_SIZE_CAMIONES);
    var camionesPage = camionService.findAll(paginaEfectiva, tamanoEfectivo);
    Map<String, RutaResponse> rutasPorCamionId = obtenerRutasPorCamionId(camionesPage.content());
    model.addAttribute("camiones", this.camionViewMapper.toViewList(camionesPage.content(), rutasPorCamionId));
    model.addAttribute("currentCamionesPage", paginaEfectiva);
    model.addAttribute("totalCamionesPages", camionesPage.totalPages());
    model.addAttribute("camionesSize", tamanoEfectivo);
    model.addAttribute("totalCamionesElements", camionesPage.totalElements());

    // Devuelve solo el trozo de HTML marcado con th:fragment="tabla-camiones"
    return "admin/gestion-camiones :: tabla-camiones";
  }

  @GetMapping({"/logistica/rutas/fragmento-rutas", "/admin/gestion-camiones/fragmento-rutas"})
  public String paginarRutas(
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "10") Integer size,
      Model model) {
    int paginaEfectiva = sanitizarPagina(page);
    int tamanoEfectivo = sanitizarTamano(size, DEFAULT_SIZE_RUTAS);
    var rutasPage = rutaService.findAll(paginaEfectiva, tamanoEfectivo);
    model.addAttribute("rutas", rutaViewMapper.toViewList(rutasPage.content()));
    model.addAttribute("currentRutasPage", paginaEfectiva);
    model.addAttribute("totalRutasPages", rutasPage.totalPages());
    model.addAttribute("rutasSize", tamanoEfectivo);
    model.addAttribute("totalRutasElements", rutasPage.totalElements());

    return "admin/gestion-camiones :: tabla-rutas";
  }

  @GetMapping({"/logistica/rutas/fragmento-solicitudes", "/admin/gestion-camiones/fragmento-solicitudes"})
  public String paginarSolicitudes(
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "5") Integer size,
      Model model) {
    int paginaEfectiva = sanitizarPagina(page);
    int tamanoEfectivo = sanitizarTamano(size, DEFAULT_SIZE_SOLICITUDES);
    var solicitudesPage = rutaService.findAllRequestPendientes(paginaEfectiva, tamanoEfectivo);
    model.addAttribute("solicitudes", rutaViewMapper.toSolicitudViewList(solicitudesPage.content()));
    model.addAttribute("currentSolicitudesPage", paginaEfectiva);
    model.addAttribute("totalSolicitudesPages", solicitudesPage.totalPages());
    model.addAttribute("solicitudesSize", tamanoEfectivo);
    model.addAttribute("totalSolicitudesElements", solicitudesPage.totalElements());

    return "admin/gestion-camiones :: tabla-solicitudes";
  }

  @GetMapping({"/logistica/entregas/fragmento-no-recibidas", "/admin/gestion-camiones/fragmento-entregas-no-recibidas"})
  public String paginarEntregasNoRecibidas(
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "5") Integer size,
      Model model) {
    cargarEntregasNoRecibidas(
        sanitizarPagina(page),
        sanitizarTamano(size, DEFAULT_SIZE_ENTREGAS_NO_RECIBIDAS),
        model);
    return "admin/gestion-camiones :: tabla-entregas-no-recibidas";
  }

  @PostMapping({"/logistica/camiones", "/admin/gestion-camiones/camiones"})
  public String crearCamion(@Valid @ModelAttribute CamionAltaForm form,
                            BindingResult bindingResult,
                            RedirectAttributes redirectAttributes) {
    if (bindingResult.hasErrors()) {
      if (bindingResult.hasFieldErrors("patente")) {
        var errorPatente = bindingResult.getFieldError("patente");
        if (errorPatente != null) {
          redirectAttributes.addFlashAttribute("errorPatente", errorPatente.getDefaultMessage());
        }
      }
      String primerError = bindingResult.getAllErrors().getFirst().getDefaultMessage();
      redirectAttributes.addFlashAttribute("mensajeError", "Datos del camión inválidos: " + primerError);
      redirectAttributes.addFlashAttribute("reabrirModalCamion", true);
      redirectAttributes.addFlashAttribute("camionFormPrevio", form);
      return "redirect:/admin/gestion-camiones#tab-camiones";
    }
    try {
      camionService.create(camionViewMapper.toRequest(form));
      redirectAttributes.addFlashAttribute("mensajeExito", "Camión patente " + form.patente() + " registrado exitosamente en la flota.");
    } catch (Exception e) {
      log.error("Error registrando camión | patente={} mensaje={}", form.patente(), e.getMessage(), e);
      String mensaje = extraerMensajeError(e);
      if (mensaje != null) {
        String lower = mensaje.toLowerCase(Locale.ROOT);
        if (lower.contains("patente") && lower.contains("existe")) {
          redirectAttributes.addFlashAttribute("errorPatente", mensaje);
        } else {
          redirectAttributes.addFlashAttribute("mensajeError", "Error al registrar el camión: " + mensaje);
        }
      } else {
        redirectAttributes.addFlashAttribute("mensajeError", "Error al registrar el camión.");
      }
      redirectAttributes.addFlashAttribute("reabrirModalCamion", true);
      redirectAttributes.addFlashAttribute("camionFormPrevio", form);
    }
    return "redirect:/admin/gestion-camiones#tab-camiones";
  }

  private void cargarEntregasNoRecibidas(int page, int size, Model model) {
    var entregasPage = entregaService.findAllPaginadas(null, List.of("NO_RECIBIDA"), page, size);
    List<EntregaNoRecibidaVista> vistas = entregasPage.content().stream()
        .map(this::aEntregaNoRecibidaVista)
        .toList();
    model.addAttribute("entregasNoRecibidas", vistas);
    model.addAttribute("currentEntregasNoRecibidasPage", page);
    model.addAttribute("totalEntregasNoRecibidasPages", entregasPage.totalPages());
    model.addAttribute("entregasNoRecibidasSize", size);
    model.addAttribute("totalEntregasNoRecibidasElements", entregasPage.totalElements());
  }

  private EntregaNoRecibidaVista aEntregaNoRecibidaVista(EntregaResponse entrega) {
    List<RegistroEstadoEntregaDTO> historial = entrega.historialRegistroEstadoEntrega();
    RegistroEstadoEntregaDTO ultimo = (historial == null || historial.isEmpty()) ? null : historial.get(historial.size() - 1);
    String estadoActual = ultimo != null && ultimo.estadoEntrega() != null ? ultimo.estadoEntrega() : "NO_RECIBIDA";
    String motivo = ultimo != null && ultimo.motivo() != null && !ultimo.motivo().isBlank()
        ? ultimo.motivo()
        : "Sin motivo informado";
    String direccion = entrega.direccion() != null
        ? entrega.direccion().calle() + " " + entrega.direccion().altura() + ", " + entrega.direccion().ciudad()
        : "Destino no disponible";
    String entidad = entrega.donaciones() == null ? "Entidad no informada"
        : entrega.donaciones().stream()
            .filter(d -> d.contactoEntidad() != null && d.contactoEntidad().alias() != null)
            .map(d -> d.contactoEntidad().alias())
            .findFirst()
            .orElse("Entidad no informada");
    return new EntregaNoRecibidaVista(entrega, entidad, direccion, estadoActual, motivo);
  }

  public record EntregaNoRecibidaVista(
      EntregaResponse entrega,
      String entidadNombre,
      String direccionFormateada,
      String estadoActual,
      String motivo
  ) {}

  private int sanitizarPagina(Integer page) {
    return page != null ? Math.max(0, page) : 0;
  }

  private int sanitizarTamano(Integer size, int defaultSize) {
    return (size != null && size > 0 && size <= 100) ? size : defaultSize;
  }

  private void cargarAtributosVaciosPorDefecto(Model model) {
    model.addAttribute("camiones", List.of());
    model.addAttribute("rutas", List.of());
    model.addAttribute("solicitudes", List.of());
    model.addAttribute("entregasNoRecibidas", List.of());
    model.addAttribute("currentCamionesPage", 0);
    model.addAttribute("totalCamionesPages", 0);
    model.addAttribute("camionesSize", DEFAULT_SIZE_CAMIONES);
    model.addAttribute("currentRutasPage", 0);
    model.addAttribute("totalRutasPages", 0);
    model.addAttribute("rutasSize", DEFAULT_SIZE_RUTAS);
    model.addAttribute("currentSolicitudesPage", 0);
    model.addAttribute("totalSolicitudesPages", 0);
    model.addAttribute("solicitudesSize", DEFAULT_SIZE_SOLICITUDES);
    model.addAttribute("currentEntregasNoRecibidasPage", 0);
    model.addAttribute("totalEntregasNoRecibidasPages", 0);
    model.addAttribute("entregasNoRecibidasSize", DEFAULT_SIZE_ENTREGAS_NO_RECIBIDAS);
    model.addAttribute("totalCamionesElements", 0L);
    model.addAttribute("totalRutasElements", 0L);
    model.addAttribute("totalSolicitudesElements", 0L);
    model.addAttribute("totalEntregasNoRecibidasElements", 0L);
    model.addAttribute("metricasFlota", new MetricasFlotaDTO(0, 0, 0, "0 kg", "0 m³"));
    model.addAttribute("metricasRutas", new MetricasRutasResponse(0, 0, 0, 0));
  }
  //TODO: Cambiar esto para pedir desde el backend generando un endpoint nuevo de camiones disponibles con su ruta activa asociada.
  private Map<String, RutaResponse> obtenerRutasPorCamionId(List<CamionResponse> camiones) {
    if (camiones == null || camiones.isEmpty()) {
      return Collections.emptyMap();
    }
    Map<String, RutaResponse> resultado = new HashMap<>();
    for (CamionResponse camion : camiones) {
      if (camion != null && !camion.disponible() && camion.id() != null) {
        try {
          RutaResponse ruta = rutaService.findByCamionId(camion.id());
          if (ruta != null) {
            resultado.put(camion.id(), ruta);
          }
        } catch (Exception e) {
          log.debug("Ruta asignada no encontrada para camión | camionId={} mensaje={}", camion.id(), e.getMessage());
        }
      }
    }
    return resultado;
  }

  @PostMapping({"/logistica/camiones/{id}/editar", "/admin/gestion-camiones/camiones/{id}/editar"})
  public String editarCamion(@PathVariable String id,
                             @Valid @ModelAttribute CamionEdicionForm form,
                             BindingResult bindingResult,
                             RedirectAttributes redirectAttributes) {
    if (bindingResult.hasErrors()) {
      String primerError = bindingResult.getAllErrors().getFirst().getDefaultMessage();
      redirectAttributes.addFlashAttribute("mensajeError", "Datos de actualización inválidos: " + primerError);
      return "redirect:/admin/gestion-camiones#tab-camiones";
    }
    try {
      camionService.update(id, camionViewMapper.toUpdateRequest(form));
      redirectAttributes.addFlashAttribute("mensajeExito", "Datos del vehículo actualizados exitosamente.");
    } catch (Exception e) {
      log.error("Error actualizando camión | camionId={} mensaje={}", id, e.getMessage(), e);
      redirectAttributes.addFlashAttribute("mensajeError", "Error al actualizar el vehículo: " + extraerMensajeError(e));
    }
    return "redirect:/admin/gestion-camiones#tab-camiones";
  }

  @PostMapping({"/logistica/camiones/{id}/eliminar", "/admin/gestion-camiones/camiones/{id}/eliminar"})
  public String eliminarCamion(@PathVariable String id, RedirectAttributes redirectAttributes) {
    try {
      camionService.delete(id);
      redirectAttributes.addFlashAttribute("mensajeExito", "Camión dado de baja exitosamente de la flota activa.");
    } catch (Exception e) {
      log.error("Error dando de baja camión | camionId={} mensaje={}", id, e.getMessage(), e);
      redirectAttributes.addFlashAttribute("mensajeError", "Error al dar de baja el camión: " + extraerMensajeError(e));
    }
    return "redirect:/admin/gestion-camiones#tab-camiones";
  }

  @PostMapping({"/logistica/rutas/generar", "/admin/gestion-camiones/rutas/generar"})
  public String solicitarGeneracionRutas(@RequestParam(name = "solicitud", required = false) List<String> solicitud,
                                         RedirectAttributes redirectAttributes) {
    try {
      if (solicitud != null && !solicitud.isEmpty()) {
        for (String id : solicitud) {
          rutaService.pollingManualById(id);
        }
        redirectAttributes.addFlashAttribute("mensajeExito", "Generación de ruta solicitada para " + solicitud.size() + " lote(s) seleccionado(s).");
      } else {
        rutaService.pollingManualAll();
        redirectAttributes.addFlashAttribute("mensajeExito", "Generación manual de rutas solicitada para todos los lotes pendientes.");
      }
    } catch (Exception e) {
      log.error("Error solicitando generación de rutas | mensaje={}", e.getMessage(), e);
      redirectAttributes.addFlashAttribute("mensajeError", "Error al disparar la generación de rutas: " + e.getMessage());
    }
    return "redirect:/admin/gestion-camiones#tab-rutas";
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
      if (wcre.getStatusCode().value() == 409) {
        return "Ya existe un vehículo registrado con esos datos.";
      }
      if (wcre.getStatusCode().value() == 404) {
        return "El vehículo especificado no fue encontrado.";
      }
      return "Error de comunicación con el servicio de logística (" + wcre.getStatusCode().value() + ").";
    }
    return e.getMessage() != null ? e.getMessage() : "Ocurrió un error inesperado al procesar la solicitud.";
  }
}
