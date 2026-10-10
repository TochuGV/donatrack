package ar.edu.utn.frba.ddsi.frontend.entidades;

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
    List<ViajeResponse> viajes;
    List<EnvioEnViaje> enviosActivos;
    String errorMapa = null;
    try {
      viajes = new ArrayList<>();
          //viajeService.findAll(true, ENTIDAD_ID_MOCK, null, null);
      enviosActivos = obtenerEnviosActivos(viajes);
      Set<String> viajesConEnviosActivos = enviosActivos.stream()
          .map(EnvioEnViaje::viajeId)
          .collect(Collectors.toSet());
      viajes = viajes.stream()
          .filter(viaje -> viajesConEnviosActivos.contains(viaje.id()))
          .toList();
    } catch (WebClientResponseException | WebClientRequestException ex) {
      viajes = List.of();
      enviosActivos = List.of();
      errorMapa = "No se pudieron cargar los viajes activos. Intente nuevamente más tarde.";
    }

    List<DonacionResponse> donaciones = List.of();
    try {
      List<DonacionResponse> respuesta = donacionService.findAllFiltered(
          new FiltrosDonacionDTO(null, null, null, null, null, null, ENTIDAD_ID_MOCK, null, null));
      donaciones = respuesta == null ? List.of() : respuesta;
    } catch (WebClientResponseException | WebClientRequestException ex) {
      if (errorMapa == null) errorMapa = "No se pudo cargar el total de donaciones asignadas.";
    }

    Map<Long, DonacionResponse> donacionesPorId = new HashMap<>();
    for (DonacionResponse donacion : donaciones) {
      if (donacion.id() != null) donacionesPorId.put(donacion.id(), donacion);
    }
    enviosActivos = enriquecerEnvios(enviosActivos, donacionesPorId);

    model.addAttribute("viajes", viajes);
    model.addAttribute("viajesUrl", "/api/mapa-viajes?entidadId=" + ENTIDAD_ID_MOCK);
    model.addAttribute("enviosActivos", enviosActivos);
    model.addAttribute("totalDonaciones", donaciones.size());
    model.addAttribute("cantidadCamiones", enviosActivos.stream()
        .map(EnvioEnViaje::patente).filter(Objects::nonNull).distinct().count());
    model.addAttribute("errorMapa", errorMapa);
    return "entidades-beneficiarias/mapa-seguimiento";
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



