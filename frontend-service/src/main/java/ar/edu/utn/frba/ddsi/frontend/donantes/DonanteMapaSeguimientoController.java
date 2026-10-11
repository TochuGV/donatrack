package ar.edu.utn.frba.ddsi.frontend.donantes;

import ar.edu.utn.frba.ddsi.common.dto.error.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion.FiltrosDonacionDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.DonacionService;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.direccion.UbicacionDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.donacion.DonacionDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.medioContacto.ContactoDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.ruta.ParadaDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.viaje.ViajeResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.services.ViajeService;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
@Controller
@RequiredArgsConstructor
public class DonanteMapaSeguimientoController {
  private static final Long DONANTE_ID_MOCK = 1L;

  private final ViajeService viajeService;

  // 1. CARGA INICIAL COMPLETA (Dashboard)
  @GetMapping({"/donantes/mapa-seguimiento", "/views/donante/mapa-seguimiento.html"})
  public String mostrarMapaSeguimiento(Model model) {
    int initialPage = 0;
    int initialSize = 1; // Forzamos paginación de 1 donación

    // Cargar datos de la primera página
    cargarFragmentoEnvios(initialPage, initialSize, model);

    model.addAttribute("totalDonaciones", 42); // MOCK: Histórico de donaciones

    // Inyectamos la URL de la API con los parámetros iniciales (Igual que Admin)
    model.addAttribute("viajesUrl", "/api/mapa-viajes?humanoId=" + DONANTE_ID_MOCK + "&page=" + initialPage + "&size=" + initialSize);

    return "donantes/mapa-seguimiento";
  }

  // 2. ENDPOINT DE FRAGMENTO HTMX (Paginación)
  @GetMapping("/donantes/mapa-seguimiento/fragmento-envios")
  public String paginarEnvios(
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "1") Integer size,
      Model model) {

    // Cargar datos de la nueva página
    cargarFragmentoEnvios(page, size, model);

    // Devolvemos EXCLUSIVAMENTE la tabla, sin el Wrapper (Igual que Admin)
    return "donantes/mapa-seguimiento :: tabla-envios";
  }

  // Lógica compartida para buscar y mapear
  private void cargarFragmentoEnvios(int page, int size, Model model) {
    PageResponse<DonacionDTO> pagina = viajeService.findAllDonacionesEnViajeByDonanteId(DONANTE_ID_MOCK, null, page, size);

    if (pagina.content() == null || pagina.content().isEmpty()) {
      model.addAttribute("enviosActivos", List.of());
      model.addAttribute("viajesMapa", List.of());
      model.addAttribute("currentEnviosPage", page);
      model.addAttribute("totalEnviosPages", 1);
      model.addAttribute("enviosSize", size);
      model.addAttribute("cantidadCamiones", 0);
      model.addAttribute("cantidadEntidades", 0);
      model.addAttribute("destinoPrincipal", "Sin destinos activos");
      return;
    }

    // Buscamos el viaje asociado a la donación actual
    List<Long> donacionIds = pagina.content().stream().map(DonacionDTO::id).toList();
    List<ViajeResponse> viajes = viajeService.getViajeByDonacionesId(donacionIds);

    List<DonacionEnViaje> enviosActivos = pagina.content().stream().map(donacion -> {
      ViajeResponse viaje = viajes.stream()
          .filter(v -> v.ruta() != null && v.ruta().paradas().stream()
              .anyMatch(p -> p.entregaAsociada() != null && p.entregaAsociada().donaciones().stream()
                  .anyMatch(d -> d.id().equals(donacion.id()))))
          .findFirst().orElse(null);

      boolean tieneViaje = viaje != null && viaje.ruta() != null;
      var camion = tieneViaje ? viaje.ruta().camionAsociado() : null;
      String entidadAlias = (donacion.contactoEntidad() != null && donacion.contactoEntidad().alias() != null)
          ? donacion.contactoEntidad().alias() : "Entidad no informada";

      return new DonacionEnViaje(
          donacion.id(),
          entidadAlias,
          camion != null ? camion.patente() : "Sin patente",
          (camion != null && camion.chofer() != null) ? camion.chofer().nombre() + " " + camion.chofer().apellido() : "Sin chofer",
          tieneViaje ? viaje.id() : null,
          1, // Parada mockeada para simplificar
          tieneViaje && viaje.ruta().paradas() != null ? viaje.ruta().paradas().size() : 0,
          (tieneViaje && viaje.ubicacionActual() != null && viaje.ubicacionActual().latitud() != null)
              ? String.format(Locale.ROOT, "%.4f, %.4f", viaje.ubicacionActual().latitud(), viaje.ubicacionActual().longitud()) : "Ubicación no disponible",
          tieneViaje && viaje.fechaUltimaActualizacion() != null ? "Reciente" : "Sin actualizar"
      );
    }).toList();

    // Atributos de la tabla
    model.addAttribute("enviosActivos", enviosActivos);
    model.addAttribute("currentEnviosPage", page);
    model.addAttribute("totalEnviosPages", pagina.totalPages());
    model.addAttribute("enviosSize", size);

    // Atributo crucial para el mapa en la carga inicial (Igual que Admin)
    model.addAttribute("viajesMapa", viajes);

    // Métricas
    model.addAttribute("cantidadCamiones", viajes.size());
    model.addAttribute("cantidadEntidades", enviosActivos.isEmpty() ? 0 : 1);
    model.addAttribute("destinoPrincipal", enviosActivos.isEmpty() ? "Sin destinos activos" : enviosActivos.get(0).entidadDestino());
  }

  public record DonacionEnViaje(
      Long donacionId, String entidadDestino, String patente, String chofer,
      String viajeId, Integer numeroParada, int cantidadParadas,
      String ubicacionActual, String fechaUltimaActualizacion
  ) {}
}