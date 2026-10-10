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
  private static final DateTimeFormatter FECHA_ULTIMA_ACTUALIZACION =
      DateTimeFormatter.ofPattern("dd/MM/yyyy - HH:mm 'hs'");

  private final DonacionService donacionService;
  private final ViajeService viajeService;
  @GetMapping({"/entidades-beneficiarias/mapa-seguimiento", "/views/entidad-beneficiaria/mapa-seguimiento.html"})
  public String mostrarMapaSeguimiento(Model model) {
    String errorMapa = null;

    // A. Cargar KPI de Donaciones Totales Asignadas (buscamos solo página 0 tamaño 1)
    long totalDonaciones = 0;
    try {
      var respuesta = donacionService.findAllFiltered(
          new FiltrosDonacionDTO(null, null, null, null, null, null, ENTIDAD_ID_MOCK, null, null), 0, 1);
      totalDonaciones = respuesta != null ? respuesta.totalElements() : 0;
    } catch (Exception ex) {
      errorMapa = "No se pudo cargar el total de donaciones asignadas.";
    }

    // B. Cargar datos globales para el Mapa interactivo
    try {
      var viajesMapaPage = viajeService.findAll(true, ENTIDAD_ID_MOCK, null, null, 0, 100);
      model.addAttribute("viajesMapa", viajesMapaPage.content());

      // KPI Camiones basados en la foto global
      List<EnvioEnViaje> todosLosEnvios = obtenerEnviosActivos(viajesMapaPage.content());
      model.addAttribute("cantidadCamiones", todosLosEnvios.stream()
          .map(EnvioEnViaje::patente).filter(Objects::nonNull).distinct().count());
    } catch (Exception ex) {
      model.addAttribute("viajesMapa", List.of());
      model.addAttribute("cantidadCamiones", 0);
      if (errorMapa == null) errorMapa = "No se pudieron cargar los viajes activos para el mapa.";
    }

    // C. Cargar Página 0 para la tabla de envíos (Fragmento)
    int enviosSize = 1;
    cargarFragmentoEnvios(0, enviosSize, model);

    model.addAttribute("totalDonaciones", totalDonaciones);
    model.addAttribute("viajesUrl", "/api/mapa-viajes?entidadId=" + ENTIDAD_ID_MOCK);
    model.addAttribute("errorMapa", errorMapa);

    return "entidades-beneficiarias/mapa-seguimiento";
  }

  // 2. ENDPOINT PARA EL FRAGMENTO HTMX (Paginación)
  @GetMapping("/entidades-beneficiarias/mapa-seguimiento/fragmento-envios")
  public String paginarEnvios(
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "1") Integer size,
      Model model) {

    cargarFragmentoEnvios(page, size, model);
    return "entidades-beneficiarias/mapa-seguimiento :: tabla-envios";
  }

  // Lógica compartida para inyectar la tabla
  private void cargarFragmentoEnvios(int page, int size, Model model) {
    try {
      // 1. Buscamos los viajes paginados de esta entidad
      PageResponse<ViajeResponse> paginaViajes = viajeService.findAll(true, ENTIDAD_ID_MOCK, null, null, page, size);

      // 2. Extraemos los envíos de la página actual
      List<EnvioEnViaje> enviosPagina = obtenerEnviosActivos(paginaViajes.content());

      // 3. OPTIMIZACIÓN: Buscamos únicamente los detalles (Lotes, etc.) de las donaciones que están en esta página
      List<Long> donacionIds = enviosPagina.stream().map(EnvioEnViaje::donacionId).distinct().toList();
      Map<Long, DonacionResponse> donacionesPorId = new HashMap<>();

      if (!donacionIds.isEmpty()) {
        donacionService.findAllById(donacionIds).forEach(d -> {
          if (d.id() != null) donacionesPorId.put(d.id(), d);
        });
      }

      // 4. Enriquecemos y mandamos a la vista
      List<EnvioEnViaje> enviosEnriquecidos = enriquecerEnvios(enviosPagina, donacionesPorId);

      model.addAttribute("enviosActivos", enviosEnriquecidos);
      model.addAttribute("currentEnviosPage", page);
      model.addAttribute("totalEnviosPages", paginaViajes.totalPages());
      model.addAttribute("enviosSize", size);

    } catch (Exception ex) {
      model.addAttribute("enviosActivos", List.of());
      model.addAttribute("currentEnviosPage", 0);
      model.addAttribute("totalEnviosPages", 1);
    }
  }

  private boolean estaEnTraslado(EntregaResponse entrega) {
    if (entrega.historialRegistroEstadoEntrega() == null
        || entrega.historialRegistroEstadoEntrega().isEmpty()) return false;
    return "EN_TRASLADO".equals(entrega.historialRegistroEstadoEntrega()
        .getLast().estadoEntrega());
  }

  private List<EnvioEnViaje> obtenerEnviosActivos(List<ViajeResponse> viajes) {
    List<EnvioEnViaje> envios = new ArrayList<>();
    for (ViajeResponse viaje : viajes) {
      if (!viaje.activo() || viaje.ruta() == null || viaje.ruta().paradas() == null) continue;
      int numeroParada = 0;
      for (ParadaDTO parada : viaje.ruta().paradas()) {
        numeroParada++;
        EntregaResponse entrega = parada.entregaAsociada();
        if (entrega == null || !estaEnTraslado(entrega) || entrega.donaciones() == null) continue;
        int paradaMostrada = parada.numero() == null ? numeroParada : parada.numero();
        for (DonacionDTO donacion : entrega.donaciones()) {
          ContactoDTO entidad = donacion.contactoEntidad();
          if (entidad == null || !ENTIDAD_ID_MOCK.equals(entidad.id())) continue;

          UbicacionDTO ubicacion = viaje.ubicacionActual();
          String coordenadas = ubicacion == null || ubicacion.latitud() == null || ubicacion.longitud() == null
              ? "Ubicación no disponible"
              : String.format(java.util.Locale.ROOT, "%.4f, %.4f", ubicacion.latitud(), ubicacion.longitud());
          String fechaActualizacion = viaje.fechaUltimaActualizacion() == null
              ? "Sin actualizar" : viaje.fechaUltimaActualizacion().format(FECHA_ULTIMA_ACTUALIZACION);
          var camion = viaje.ruta().camionAsociado();
          String chofer = camion == null || camion.chofer() == null
              ? "Chofer no informado"
              : camion.chofer().nombre() + " " + camion.chofer().apellido();
          ContactoDTO donante = donacion.contactoDonante();

          envios.add(new EnvioEnViaje(
              donacion.id(), null, null, null,
              donante == null || donante.alias() == null ? "Donante no informado" : donante.alias(),
              camion == null ? "Patente no informada" : camion.patente(),
              chofer, viaje.id(), paradaMostrada, viaje.ruta().paradas().size(),
              coordenadas, fechaActualizacion));
        }
      }
    }
    return envios;
  }

  private List<EnvioEnViaje> enriquecerEnvios(
      List<EnvioEnViaje> envios, Map<Long, DonacionResponse> donacionesPorId) {
    return envios.stream().map(envio -> {
      DonacionResponse donacion = donacionesPorId.get(envio.donacionId());
      if (donacion == null) return envio;
      Long loteId = donacion.lote() == null ? null : donacion.lote().id();
      String descripcionLote = donacion.lote() == null ? null : donacion.lote().descripcion();
      return new EnvioEnViaje(
          envio.donacionId(), loteId, descripcionLote, donacion.subcategoria(),
          envio.donante(), envio.patente(), envio.chofer(), envio.viajeId(),
          envio.numeroParada(), envio.cantidadParadas(), envio.ubicacionActual(),
          envio.fechaUltimaActualizacion());
    }).toList();
  }

  public record EnvioEnViaje(
      Long donacionId,
      Long loteId,
      String descripcionLote,
      String subcategoria,
      String donante,
      String patente,
      String chofer,
      String viajeId,
      Integer numeroParada,
      int cantidadParadas,
      String ubicacionActual,
      String fechaUltimaActualizacion
  ) {}
}



