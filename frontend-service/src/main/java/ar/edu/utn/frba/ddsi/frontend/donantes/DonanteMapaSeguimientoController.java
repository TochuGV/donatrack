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
  private static final DateTimeFormatter FECHA_ULTIMA_ACTUALIZACION =
      DateTimeFormatter.ofPattern("dd/MM/yyyy - HH:mm 'hs'");
  //TODO: LO QUE HABRIA QUE HACER SERIA. BUSCAR ENVIOS ASOCIADOS A DONANTE, PAGINAR, Y LUEGO BUSCAR VIAJE ASOCIADO A ENVIO PARA EL MAPA
  private final DonacionService donacionService;
  private final ViajeService viajeService;
  @GetMapping({"/donantes/mapa-seguimiento", "/views/donante/mapa-seguimiento.html"})
  public String mostrarMapaSeguimiento(Model model) {

    // A. Datos para el mapa interactivo (JS): Traemos un bloque grande para ubicar todos los camiones
    try {
      var viajesMapaPage = viajeService.findAll(true, null, DONANTE_ID_MOCK, null, 0, 100);
      model.addAttribute("viajesMapa", viajesMapaPage.content());
    } catch (Exception ex) {
      model.addAttribute("viajesMapa", List.of());
      model.addAttribute("errorMapa", "No se pudieron cargar los viajes activos para el mapa.");
    }

    // B. Datos para la tabla HTML: Cargamos solo la página 0
    cargarFragmentoEnvios(0, 1, model);
    model.addAttribute("viajesUrl", "/api/mapa-viajes?humanoId=" + DONANTE_ID_MOCK);

    return "donantes/mapa-seguimiento";
  }

  // 2. ENDPOINT PARA HTMX (Paginación de la tabla)
  @GetMapping("/donantes/mapa-seguimiento/fragmento-envios")
  public String paginarEnvios(
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "1") Integer size,
      Model model) {

    cargarFragmentoEnvios(page, size, model);

    return "donantes/mapa-seguimiento :: tabla-envios";
  }

  // Lógica centralizada para no repetir código
  private void cargarFragmentoEnvios(int page, int size, Model model) {
    try {
      PageResponse<ViajeResponse> paginaViajes = viajeService.findAll(true, null, DONANTE_ID_MOCK, null, page, size);

      // Mapeo en memoria de Viajes -> Envíos
      List<DonacionEnViaje> enviosPagina = obtenerEnviosActivos(paginaViajes.content());

      model.addAttribute("enviosActivos", enviosPagina);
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


  private List<DonacionEnViaje> obtenerEnviosActivos(List<ViajeResponse> viajes) {
    List<DonacionEnViaje> envios = new ArrayList<>();
    for (ViajeResponse viaje : viajes) {
      if (!viaje.activo() || viaje.ruta() == null || viaje.ruta().paradas() == null) continue;
      for (ParadaDTO parada : viaje.ruta().paradas()) {
        EntregaResponse entrega = parada.entregaAsociada();
        if (entrega == null || !estaEnTraslado(entrega) || entrega.donaciones() == null) continue;
        for (DonacionDTO donacion : entrega.donaciones()) {
          ContactoDTO donante = donacion.contactoDonante();
          if (donante == null || !DONANTE_ID_MOCK.equals(donante.id())) continue;

          ContactoDTO entidad = donacion.contactoEntidad();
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

          envios.add(new DonacionEnViaje(
              donacion.id(), entidad == null || entidad.alias() == null
                  ? "Entidad no informada" : entidad.alias(),
              camion == null ? "Patente no informada" : camion.patente(),
              chofer, viaje.id(), parada.numero(),
              viaje.ruta().paradas().size(), coordenadas, fechaActualizacion));
        }
      }
    }
    return envios;
  }

  public record DonacionEnViaje(
      Long donacionId,
      String entidadDestino,
      String patente,
      String chofer,
      String viajeId,
      Integer numeroParada,
      int cantidadParadas,
      String ubicacionActual,
      String fechaUltimaActualizacion
  ) {}
}



