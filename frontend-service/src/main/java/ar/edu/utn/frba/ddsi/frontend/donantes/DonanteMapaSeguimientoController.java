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
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
@Slf4j // Necesario para imprimir en consola
@Controller
@RequiredArgsConstructor
@PreAuthorize("hasRole('DONANTE')")
public class DonanteMapaSeguimientoController {

  private static final Long DONANTE_ID_MOCK = 1L;

  private final ViajeService viajeService;

  @GetMapping({"/donantes/mapa-seguimiento", "/views/donante/mapa-seguimiento.html"})
  public String mostrarMapaSeguimiento(Model model) {
    cargarFragmentoEnvios(0, 1, model);
    model.addAttribute("viajesUrl", "/api/mapa-viajes?humanoId=" + DONANTE_ID_MOCK + "&page=0&size=1");
    return "donantes/mapa-seguimiento";
  }

  @GetMapping("/donantes/mapa-seguimiento/fragmento-envios")
  public String paginarEnvios(
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "1") Integer size,
      Model model) {
    cargarFragmentoEnvios(page, size, model);
    return "donantes/mapa-seguimiento :: tabla-envios";
  }

  private void cargarFragmentoEnvios(int page, int size, Model model) {

    PageResponse<DonacionDTO> pagina = viajeService.findAllDonacionesEnViajeByDonanteId(DONANTE_ID_MOCK, null, page, size);

    if (pagina == null || pagina.content() == null || pagina.content().isEmpty()) {
      model.addAttribute("enviosActivos", List.of());
      model.addAttribute("currentEnviosPage", page);
      model.addAttribute("totalEnviosPages", 1);
      model.addAttribute("enviosSize", size);
      return;
    }


    List<Long> donacionIds = pagina.content().stream().map(DonacionDTO::id).toList();
    log.info("Buscando viaje para las donaciones: {}", donacionIds);

    List<ViajeResponse> viajes = viajeService.getViajeByDonacionesId(donacionIds);
    log.info("Cantidad de viajes encontrados: {}", viajes != null ? viajes.size() : "NULL");

    List<DonacionEnViaje> enviosActivos = pagina.content().stream().map(donacion -> {

      ViajeResponse viaje = (viajes != null && !viajes.isEmpty()) ? viajes.get(0) : null;

      boolean tieneViaje = viaje != null && viaje.ruta() != null;
      var camion = tieneViaje ? viaje.ruta().camionAsociado() : null;

      return new DonacionEnViaje(
          donacion.id(),
          (donacion.contactoEntidad() != null) ? donacion.contactoEntidad().alias() : "Sin alias",
          (camion != null) ? camion.patente() : "Sin patente",
          (camion != null && camion.chofer() != null) ? camion.chofer().nombre() : "Sin chofer",
          (tieneViaje) ? viaje.id() : null,
          1,
          (tieneViaje && viaje.ruta().paradas() != null) ? viaje.ruta().paradas().size() : 0,
          "Ubicación pendiente",
          "Actualización pendiente"
      );
    }).toList();

    model.addAttribute("enviosActivos", enviosActivos);
    model.addAttribute("currentEnviosPage", page);
    model.addAttribute("totalEnviosPages", pagina.totalPages());
    model.addAttribute("enviosSize", size);
    model.addAttribute("viajesMapa", viajes != null ? viajes : List.of());
  }

  public record DonacionEnViaje(
      Long donacionId, String entidadDestino, String patente, String chofer,
      String viajeId, Integer numeroParada, int cantidadParadas,
      String ubicacionActual, String fechaUltimaActualizacion
  ) {}
}