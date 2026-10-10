package ar.edu.utn.frba.ddsi.frontend.donantes;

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
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Controller
@RequiredArgsConstructor
public class DonanteMapaSeguimientoController {
  private static final Long DONANTE_ID_MOCK = 1L;
  private static final DateTimeFormatter FECHA_ULTIMA_ACTUALIZACION =
      DateTimeFormatter.ofPattern("dd/MM/yyyy - HH:mm 'hs'");

  private final DonacionService donacionService;
  private final ViajeService viajeService;

  @GetMapping({"/donantes/mapa-seguimiento", "/views/donante/mapa-seguimiento.html"})
  public String mostrarMapaSeguimiento(Model model) {
    List<ViajeResponse> viajes;
    List<DonacionEnViaje> enviosActivos;
    String errorMapa = null;
    try {
      viajes = new ArrayList<>();
          //viajeService.findAll(true, null, DONANTE_ID_MOCK, null);
      enviosActivos = obtenerEnviosActivos(viajes);
      Set<String> viajesConEnviosActivos = enviosActivos.stream()
          .map(DonacionEnViaje::viajeId)
          .collect(Collectors.toSet());
      viajes = viajes.stream()
          .filter(viaje -> viajesConEnviosActivos.contains(viaje.id()))
          .toList();
    } catch (WebClientResponseException | WebClientRequestException ex) {
      viajes = List.of();
      enviosActivos = List.of();
      errorMapa = "No se pudieron cargar los viajes activos. Intente nuevamente más tarde.";
    }

    long totalDonaciones = 0;
    try {
      List<DonacionResponse> donaciones = donacionService.findAllFiltered(
          new FiltrosDonacionDTO(DONANTE_ID_MOCK, null, null, null, null, null, null, null, null));
      totalDonaciones = donaciones == null ? 0 : donaciones.size();
    } catch (WebClientResponseException | WebClientRequestException ex) {
      if (errorMapa == null) errorMapa = "No se pudo cargar el total histórico de donaciones.";
    }

    List<String> destinos = enviosActivos.stream()
        .map(DonacionEnViaje::entidadDestino)
        .filter(Objects::nonNull)
        .distinct()
        .toList();
    model.addAttribute("viajes", viajes);
    model.addAttribute("viajesUrl", "/api/mapa-viajes?humanoId=" + DONANTE_ID_MOCK);
    model.addAttribute("enviosActivos", enviosActivos);
    model.addAttribute("totalDonaciones", totalDonaciones);
    model.addAttribute("cantidadCamiones", enviosActivos.stream()
        .map(DonacionEnViaje::patente).filter(Objects::nonNull).distinct().count());
    model.addAttribute("cantidadEntidades", destinos.size());
    model.addAttribute("destinoPrincipal", destinos.isEmpty()
        ? "Sin destinos activos"
        : destinos.size() == 1 ? destinos.getFirst() : "Varias entidades beneficiarias");
    model.addAttribute("errorMapa", errorMapa);
    return "donantes/mapa-seguimiento";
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



