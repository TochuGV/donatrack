package ar.edu.utn.frba.ddsi.frontend.entidades;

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
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('ENTIDAD_BENEFICIARIA')")
public class EntidadMapaSeguimientoController {

  private static final Long ENTIDAD_ID_MOCK = 1L;
  private static final DateTimeFormatter FECHA_ULTIMA_ACTUALIZACION = DateTimeFormatter.ofPattern("dd/MM/yyyy - HH:mm 'hs'");

  private final DonacionService donacionService;
  private final ViajeService viajeService;

  // 1. CARGA INICIAL COMPLETA
  @PreAuthorize("hasRole('ENTIDAD_BENEFICIARIA') and hasAnyAuthority('VER_ENTREGAS')")
  @GetMapping({"/entidades-beneficiarias/mapa-seguimiento", "/views/entidad-beneficiaria/mapa-seguimiento.html"})
  public String mostrarMapaSeguimiento(Model model) {
    int initialPage = 0;
    int initialSize = 1; // Paginación de a 1

    // A. Cargar datos de la primera página
    cargarFragmentoEnvios(initialPage, initialSize, model);

    // B. Cargar KPI Global
    long totalDonaciones = 0;
    try {
      var respuesta = donacionService.findAllFiltered(
          new FiltrosDonacionDTO(null, null, null, null, null, null, ENTIDAD_ID_MOCK, null, null), 0, 1);
      totalDonaciones = respuesta != null ? respuesta.totalElements() : 0;
    } catch (Exception ex) {
      // Ignorar, queda en 0
    }
    model.addAttribute("totalDonaciones", totalDonaciones);

    // C. Inyectar la URL para el fetch del JavaScript
    model.addAttribute("viajesUrl", "/api/mapa-viajes?entidadId=" + ENTIDAD_ID_MOCK + "&page=" + initialPage + "&size=" + initialSize);

    return "entidades-beneficiarias/mapa-seguimiento";
  }

  // 2. ENDPOINT PARA HTMX
  @PreAuthorize("hasRole('ENTIDAD_BENEFICIARIA') and hasAnyAuthority('VER_ENTREGAS')")
  @GetMapping("/entidades-beneficiarias/mapa-seguimiento/fragmento-envios")
  public String paginarEnvios(
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "1") Integer size,
      Model model) {

    cargarFragmentoEnvios(page, size, model);

    // Devolvemos EXCLUSIVAMENTE la tabla
    return "entidades-beneficiarias/mapa-seguimiento :: tabla-envios";
  }

  // ==========================================================
  // Lógica centralizada: 1 Entrega = 1 Fila
  // ==========================================================
  private void cargarFragmentoEnvios(int page, int size, Model model) {
    PageResponse<EntregaResponse> pagina = viajeService.findAllEntregasEnViajeByEntidadId(ENTIDAD_ID_MOCK, page, size);

    if (pagina.content() == null || pagina.content().isEmpty()) {
      model.addAttribute("entregasActivas", List.of());
      model.addAttribute("viajesMapa", List.of());
      model.addAttribute("currentEnviosPage", page);
      model.addAttribute("totalEnviosPages", 1);
      model.addAttribute("enviosSize", size);
      model.addAttribute("cantidadCamiones", 0);
      return;
    }

    // 1. Buscamos los Viajes asociados a estas entregas en 1 sola petición
    List<ViajeResponse> viajes = viajeService.getViajeByEntregasId(
        pagina.content().stream().map(EntregaResponse::id).toList()
    );

    // 2. Mapeo directo: Transformamos cada Entrega en una Vista para la tabla
    List<EntregaEnMapaVista> entregasActivas = pagina.content().stream().map(entrega -> {

      // Encontramos el viaje de esta entrega específica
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

    // Atributos para la tabla
    model.addAttribute("entregasActivas", entregasActivas);
    model.addAttribute("currentEnviosPage", page);
    model.addAttribute("totalEnviosPages", pagina.totalPages());
    model.addAttribute("enviosSize", size);

    // Atributos para el mapa (Solo de esta página)
    model.addAttribute("viajesMapa", viajes);
    model.addAttribute("cantidadCamiones", viajes.size());
  }

  // Nuevo Record simplificado para representar 1 Entrega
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