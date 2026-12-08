package ar.edu.utn.frba.ddsi.frontend.web.entidades.controllers;

import ar.edu.utn.frba.ddsi.common.dto.pageable.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.FiltrosDonacionDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.DonacionService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.EntidadBeneficiariaService;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.viaje.ViajeResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.services.EntregaService;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.services.ViajeService;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;

@Slf4j
@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('ENTIDAD_BENEFICIARIA')")
public class EntidadMapaSeguimientoController {

  private static final DateTimeFormatter FECHA_ULTIMA_ACTUALIZACION = DateTimeFormatter.ofPattern("dd/MM/yyyy - HH:mm 'hs'");

  private final DonacionService donacionService;
  private final ViajeService viajeService;
  private final EntidadBeneficiariaService entidadBeneficiariaService;

  @PreAuthorize("hasRole('ENTIDAD_BENEFICIARIA') and hasAnyAuthority('VER_ENTREGAS')")
  @GetMapping({"/entidades-beneficiarias/mapa-seguimiento", "/views/entidad-beneficiaria/mapa-seguimiento.html"})
  public String mostrarMapaSeguimiento(
      @SessionAttribute("userId") Long userId,
      Model model) {
    int initialPage = 0;
    int initialSize = 5;

    boolean logisticaDisponible = true;
    Long idEntidad = null;
    try {
      idEntidad = entidadBeneficiariaService.findByUserId(userId).id();
      cargarFragmentoEnvios(idEntidad, initialPage, initialSize, model);
    } catch (RuntimeException e) {
      log.warn("Mapa de seguimiento de entidad no disponible | userId={} mensaje={}", userId, e.getMessage());
      logisticaDisponible = false;
    }

    model.addAttribute("logisticaDisponible", logisticaDisponible);
    if (logisticaDisponible && idEntidad != null) {
      long totalDonaciones = 0;
      try {
        var respuesta = donacionService.findAllFiltered(
            new FiltrosDonacionDTO(null, null, null, null, null, null, idEntidad, null, null), 0, 1);
        totalDonaciones = respuesta != null ? respuesta.totalElements() : 0;
      } catch (Exception ex) {
        // Ignorar, queda en 0
      }

      model.addAttribute("totalDonaciones", totalDonaciones);
      model.addAttribute("entidadId", idEntidad);
      model.addAttribute("viajesUrl", "/api/mapa-viajes?entidadId=" + idEntidad + "&page=0&size=50");
    }

    return "entidades-beneficiarias/mapa-seguimiento";
  }

  @PreAuthorize("hasRole('ENTIDAD_BENEFICIARIA') and hasAnyAuthority('VER_ENTREGAS')")
  @GetMapping("/entidades-beneficiarias/mapa-seguimiento/fragmento-envios")
  public String paginarEnvios(
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "5") Integer size,
      @SessionAttribute("userId") Long userId,
      Model model) {
    int paginaEfectiva = page != null ? Math.max(0, page) : 0;
    int tamanoEfectivo = (size != null && size > 0 && size <= 100) ? size : 5;

    boolean logisticaDisponible = true;
    Long idEntidad = null;
    try {
      idEntidad = entidadBeneficiariaService.findByUserId(userId).id();
      cargarFragmentoEnvios(idEntidad, paginaEfectiva, tamanoEfectivo, model);
    } catch (RuntimeException e) {
      log.warn("Fragmento de entregas en seguimiento no disponible | userId={} mensaje={}", userId, e.getMessage());
      logisticaDisponible = false;
    }
    model.addAttribute("logisticaDisponible", logisticaDisponible);

    // CORRECCIÓN: Mantener el entidadId al paginar para el JS
    if (idEntidad != null) {
      model.addAttribute("entidadId", idEntidad);
    }

    return "entidades-beneficiarias/mapa-seguimiento :: tabla-envios";
  }

  private void cargarFragmentoEnvios(Long idEntidad, int page, int size, Model model) {
    PageResponse<EntregaResponse> pagina = viajeService.findAllEntregasEnViajeByEntidadId(idEntidad, page, size);

    if (pagina.content() == null || pagina.content().isEmpty()) {
      model.addAttribute("entregasActivas", List.of());
      model.addAttribute("viajesMapa", List.of());
      model.addAttribute("currentEnviosPage", page);
      model.addAttribute("totalEnviosPages", 1);
      model.addAttribute("enviosSize", size);
      model.addAttribute("totalEnviosElements", 0L);
      model.addAttribute("cantidadCamiones", 0);
      return;
    }

    List<ViajeResponse> viajes = viajeService.getViajeByEntregasId(
        pagina.content().stream().map(EntregaResponse::id).toList()
    );

    List<EntregaEnMapaVista> entregasActivas = pagina.content().stream().map(entrega -> {
      ViajeResponse viaje = viajes.stream()
          .filter(v -> v.ruta() != null && v.ruta().paradas() != null && v.ruta().paradas().stream()
              .anyMatch(p -> p.entregaAsociada() != null && entrega.id().equals(p.entregaAsociada().id())))
          .findFirst().orElse(null);

      boolean tieneViaje = viaje != null && viaje.ruta() != null;
      var camion = tieneViaje ? viaje.ruta().camionAsociado() : null;
      int cantDonaciones = entrega.donaciones() != null ? entrega.donaciones().size() : 0;

      return new EntregaEnMapaVista(
          entrega.id(),
          cantDonaciones,
          (camion != null) ? camion.patente() : "Sin patente",
          (camion != null && camion.chofer() != null) ? camion.chofer().nombre() + " " + camion.chofer().apellido() : "Sin chofer",
          (tieneViaje) ? viaje.id() : null,
          (tieneViaje && viaje.ubicacionActual() != null && viaje.ubicacionActual().latitud() != null)
              ? String.format(Locale.ROOT, "%.4f, %.4f", viaje.ubicacionActual().latitud(), viaje.ubicacionActual().longitud()) : "Ubicación no disponible",
          (tieneViaje && viaje.fechaUltimaActualizacion() != null)
              ? viaje.fechaUltimaActualizacion().format(FECHA_ULTIMA_ACTUALIZACION) : "Sin actualizar"
      );
    }).toList();

    model.addAttribute("entregasActivas", entregasActivas);
    model.addAttribute("currentEnviosPage", page);
    model.addAttribute("totalEnviosPages", pagina.totalPages());
    model.addAttribute("enviosSize", size);
    model.addAttribute("totalEnviosElements", pagina.totalElements());

    model.addAttribute("viajesMapa", viajes);
    model.addAttribute("cantidadCamiones", viajes.size());
  }

  public record EntregaEnMapaVista(
      String entregaId,
      int cantidadDonaciones,
      String patente,
      String chofer,
      String viajeId,
      String ubicacionActual,
      String fechaUltimaActualizacion
  ) {}
}