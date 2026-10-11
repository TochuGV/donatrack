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
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
@Controller
@RequiredArgsConstructor
public class EntidadMapaSeguimientoController {
  private static final Long ENTIDAD_ID_MOCK = 1L;
  private static final DateTimeFormatter FECHA_ULTIMA_ACTUALIZACION = DateTimeFormatter.ofPattern("dd/MM/yyyy - HH:mm 'hs'");

  private final DonacionService donacionService;
  private final ViajeService viajeService;

  // 1. CARGA INICIAL COMPLETA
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
  @GetMapping("/entidades-beneficiarias/mapa-seguimiento/fragmento-envios")
  public String paginarEnvios(
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "1") Integer size,
      Model model) {

    cargarFragmentoEnvios(page, size, model);

    // Devolvemos EXCLUSIVAMENTE la tabla
    return "entidades-beneficiarias/mapa-seguimiento :: tabla-envios";
  }

  // Lógica centralizada
  private void cargarFragmentoEnvios(int page, int size, Model model) {
    PageResponse<EntregaResponse> pagina = viajeService.findAllEntregasEnViajeByEntidadId(ENTIDAD_ID_MOCK, page, size);

    if (pagina.content() == null || pagina.content().isEmpty()) {
      model.addAttribute("enviosActivos", List.of());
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

    // 2. Buscamos los detalles de las Donaciones (Lotes/Subcategorías) en 1 sola petición
    Map<Long, DonacionResponse> donacionesDetalle = donacionService.findAllById(
        pagina.content().stream().flatMap(e -> e.donaciones().stream()).map(DonacionDTO::id).toList()
    ).stream().collect(Collectors.toMap(DonacionResponse::id, d -> d));

    // 3. Mapeo directo y funcional
    List<EnvioEnViaje> enviosActivos = pagina.content().stream().flatMap(entrega -> {

      // Encontramos el viaje de esta entrega
      ViajeResponse viaje = viajes.stream()
          .filter(v -> v.ruta() != null && v.ruta().paradas() != null && v.ruta().paradas().stream()
              .anyMatch(p -> p.entregaAsociada() != null && entrega.id().equals(p.entregaAsociada().id())))
          .findFirst().orElse(null);

      return entrega.donaciones().stream()
          .filter(d -> d.contactoEntidad() != null && ENTIDAD_ID_MOCK.equals(d.contactoEntidad().id()))
          .map(donacion -> {
            DonacionResponse detalle = donacionesDetalle.get(donacion.id());
            boolean tieneViaje = viaje != null && viaje.ruta() != null;
            var camion = tieneViaje ? viaje.ruta().camionAsociado() : null;

            return new EnvioEnViaje(
                donacion.id(),
                (detalle != null && detalle.lote() != null) ? detalle.lote().id() : null,
                (detalle != null && detalle.lote() != null) ? detalle.lote().descripcion() : null,
                (detalle != null) ? detalle.subcategoria() : null,
                (donacion.contactoDonante() != null && donacion.contactoDonante().alias() != null) ? donacion.contactoDonante().alias() : "Sin alias",
                (camion != null) ? camion.patente() : "Sin patente",
                (camion != null && camion.chofer() != null) ? camion.chofer().nombre() + " " + camion.chofer().apellido() : "Sin chofer",
                (tieneViaje) ? viaje.id() : null,
                1, // Parada mockeada (o calcular index si se desea)
                (tieneViaje && viaje.ruta().paradas() != null) ? viaje.ruta().paradas().size() : 0,
                (tieneViaje && viaje.ubicacionActual() != null && viaje.ubicacionActual().latitud() != null)
                    ? String.format(Locale.ROOT, "%.4f, %.4f", viaje.ubicacionActual().latitud(), viaje.ubicacionActual().longitud()) : "Ubicación no disponible",
                (tieneViaje && viaje.fechaUltimaActualizacion() != null)
                    ? viaje.fechaUltimaActualizacion().format(FECHA_ULTIMA_ACTUALIZACION) : "Sin actualizar"
            );
          });
    }).toList();

    // Atributos para la tabla
    model.addAttribute("enviosActivos", enviosActivos);
    model.addAttribute("currentEnviosPage", page);
    model.addAttribute("totalEnviosPages", pagina.totalPages());
    model.addAttribute("enviosSize", size);

    // Atributos para el mapa (Solo de esta página)
    model.addAttribute("viajesMapa", viajes);
    model.addAttribute("cantidadCamiones", viajes.size());
  }

  public record EnvioEnViaje(
      Long donacionId, Long loteId, String descripcionLote, String subcategoria,
      String donante, String patente, String chofer, String viajeId,
      Integer numeroParada, int cantidadParadas, String ubicacionActual, String fechaUltimaActualizacion
  ) {}
}