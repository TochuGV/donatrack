package ar.edu.utn.frba.ddsi.frontend.web.donantes.controllers;

import ar.edu.utn.frba.ddsi.common.dto.pageable.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.donacion.DonacionDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.viaje.ViajeResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.services.ViajeService;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Slf4j
@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('DONANTE')")
public class DonanteMapaSeguimientoController {

  private static final DateTimeFormatter FECHA_ULTIMA_ACTUALIZACION = DateTimeFormatter.ofPattern("dd/MM/yyyy - HH:mm 'hs'");

  private final ViajeService viajeService;

  @GetMapping({"/donantes/mapa-seguimiento", "/views/donante/mapa-seguimiento.html"})
  public String mostrarMapaSeguimiento(
      @SessionAttribute(value = "donanteId", required = false) Long donanteId,
      @SessionAttribute(value = "tipoDonante", required = false) String tipoDonante,
      Model model) {

    if (donanteId == null || tipoDonante == null) {
      throw WebClientResponseException.create(
          HttpStatus.SERVICE_UNAVAILABLE.value(),
          "Datos de sesión de donante no disponibles",
          HttpHeaders.EMPTY,
          new byte[0],
          null
      );
    }

    boolean logisticaDisponible = true;
    try {
      cargarFragmentoEnvios(donanteId, tipoDonante, 0, 5, model);
    } catch (RuntimeException e) {
      log.warn("Mapa de seguimiento de donante no disponible | donanteId={} mensaje={}", donanteId, e.getMessage());
      logisticaDisponible = false;
    }

    model.addAttribute("logisticaDisponible", logisticaDisponible);
    if (logisticaDisponible) {
      String paramId = "JURIDICA".equals(tipoDonante) ? "juridicaId" : "humanoId";
      model.addAttribute("viajesUrl", "/api/mapa-viajes?" + paramId + "=" + donanteId + "&page=0&size=50");
    }

    model.addAttribute("donanteId", donanteId);
    model.addAttribute("tipoDonante", tipoDonante);

    return "donantes/mapa-seguimiento";
  }

  @GetMapping("/donantes/mapa-seguimiento/fragmento-envios")
  public String paginarEnvios(
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "5") Integer size,
      @SessionAttribute(value = "donanteId", required = false) Long donanteId,
      @SessionAttribute(value = "tipoDonante", required = false) String tipoDonante,
      Model model) {
    if (donanteId == null || tipoDonante == null) {
      throw WebClientResponseException.create(
          HttpStatus.SERVICE_UNAVAILABLE.value(),
          "Datos de sesión de donante no disponibles",
          HttpHeaders.EMPTY,
          new byte[0],
          null
      );
    }

    int paginaEfectiva = page != null ? Math.max(0, page) : 0;
    int tamanoEfectivo = (size != null && size > 0 && size <= 100) ? size : 5;

    model.addAttribute("donanteId", donanteId);
    model.addAttribute("tipoDonante", tipoDonante);

    boolean logisticaDisponible = true;
    try {
      cargarFragmentoEnvios(donanteId, tipoDonante, paginaEfectiva, tamanoEfectivo, model);
    } catch (RuntimeException e) {
      log.warn("Fragmento de envíos de donante no disponible | donanteId={} mensaje={}", donanteId, e.getMessage());
      logisticaDisponible = false;
    }
    model.addAttribute("logisticaDisponible", logisticaDisponible);
    return "donantes/mapa-seguimiento :: tabla-envios";
  }

  private void cargarFragmentoEnvios(Long idDonante, String tipoDonante, int page, int size, Model model) {

    PageResponse<DonacionDTO> pagina;
    if ("JURIDICA".equals(tipoDonante)){
      pagina = viajeService.findAllDonacionesEnViajeByDonanteId(null, idDonante, page, size);
    }else{
      pagina = viajeService.findAllDonacionesEnViajeByDonanteId(idDonante, null, page, size);
    }
    if (pagina == null || pagina.content() == null || pagina.content().isEmpty()) {
      model.addAttribute("enviosActivos", List.of());
      model.addAttribute("currentEnviosPage", page);
      model.addAttribute("totalEnviosPages", 1);
      model.addAttribute("enviosSize", size);
      model.addAttribute("totalEnviosElements", 0L);
      model.addAttribute("cantidadCamiones", 0);
      model.addAttribute("viajesMapa", List.of());
      return;
    }

    List<Long> donacionIds = pagina.content().stream().map(DonacionDTO::id).toList();
    log.debug("Consultando viajes para seguimiento de donaciones | cantidadDonaciones={}", donacionIds.size());

    List<ViajeResponse> viajes = viajeService.getViajeByDonacionesId(donacionIds);
    log.debug("Viajes encontrados para seguimiento de donaciones | viajes={}", viajes != null ? viajes.size() : 0);

    List<DonacionEnViaje> enviosActivos = pagina.content().stream().map(donacion -> {

      ViajeResponse viaje = (viajes == null) ? null : viajes.stream()
          .filter(v -> v.ruta() != null && v.ruta().paradas() != null && v.ruta().paradas().stream()
              .anyMatch(p -> p.entregaAsociada() != null && p.entregaAsociada().donaciones() != null &&
                  p.entregaAsociada().donaciones().stream().anyMatch(d -> donacion.id().equals(d.id()))))
          .findFirst()
          .orElse(viajes.isEmpty() ? null : viajes.get(0));

      boolean tieneViaje = viaje != null && viaje.ruta() != null;
      var camion = tieneViaje ? viaje.ruta().camionAsociado() : null;

      int numeroParada = 1;
      int cantidadParadas = (tieneViaje && viaje.ruta().paradas() != null) ? viaje.ruta().paradas().size() : 0;
      if (tieneViaje && viaje.ruta().paradas() != null) {
        for (int i = 0; i < viaje.ruta().paradas().size(); i++) {
          var p = viaje.ruta().paradas().get(i);
          if (p.entregaAsociada() != null && p.entregaAsociada().donaciones() != null &&
              p.entregaAsociada().donaciones().stream().anyMatch(d -> donacion.id().equals(d.id()))) {
            numeroParada = p.numero() != null ? p.numero() : (i + 1);
            break;
          }
        }
      }

      String ubicacionActual = (tieneViaje && viaje.ubicacionActual() != null && viaje.ubicacionActual().latitud() != null)
          ? String.format(Locale.ROOT, "%.4f, %.4f", viaje.ubicacionActual().latitud(), viaje.ubicacionActual().longitud())
          : "Ubicación no disponible";

      String fechaUltimaActualizacion = (tieneViaje && viaje.fechaUltimaActualizacion() != null)
          ? viaje.fechaUltimaActualizacion().format(FECHA_ULTIMA_ACTUALIZACION)
          : "Sin actualizar";

      String chofer = (camion != null && camion.chofer() != null)
          ? (camion.chofer().nombre() + (camion.chofer().apellido() != null ? " " + camion.chofer().apellido() : ""))
          : "Sin chofer";

      return new DonacionEnViaje(
          donacion.id(),
          (donacion.contactoEntidad() != null) ? donacion.contactoEntidad().alias() : "Sin alias",
          (camion != null) ? camion.patente() : "Sin patente",
          chofer,
          (tieneViaje) ? viaje.id() : null,
          numeroParada,
          cantidadParadas,
          ubicacionActual,
          fechaUltimaActualizacion
      );
    }).toList();

    model.addAttribute("enviosActivos", enviosActivos);
    model.addAttribute("currentEnviosPage", page);
    model.addAttribute("totalEnviosPages", pagina.totalPages());
    model.addAttribute("enviosSize", size);
    model.addAttribute("totalEnviosElements", pagina.totalElements());
    model.addAttribute("cantidadCamiones", viajes != null ? viajes.size() : 0);
    model.addAttribute("viajesMapa", viajes != null ? viajes : List.of());
  }

  public record DonacionEnViaje(
      Long donacionId, String entidadDestino, String patente, String chofer,
      String viajeId, Integer numeroParada, int cantidadParadas,
      String ubicacionActual, String fechaUltimaActualizacion
  ) {}
}
