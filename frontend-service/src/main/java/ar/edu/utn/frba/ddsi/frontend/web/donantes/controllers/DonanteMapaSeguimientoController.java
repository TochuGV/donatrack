package ar.edu.utn.frba.ddsi.frontend.web.donantes.controllers;

import ar.edu.utn.frba.ddsi.common.dto.pageable.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaHumana.PersonaHumanaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaJuridica.PersonaJuridicaResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.PersonaHumanaService;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.services.PersonaJuridicaService;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.donacion.DonacionDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.dto.viaje.ViajeResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.logistica.services.ViajeService;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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
@PreAuthorize("hasRole('DONANTE')")
public class DonanteMapaSeguimientoController {
  private final ViajeService viajeService;
  private final PersonaHumanaService personaHumanaService;
  private final PersonaJuridicaService personaJuridicaService;

  @GetMapping({"/donantes/mapa-seguimiento", "/views/donante/mapa-seguimiento.html"})
  public String mostrarMapaSeguimiento(
      @SessionAttribute("userId") Long userId,
      Model model) {

    Map<Long, String> parIdTipoDonante = this.obtenerIdDonante(userId);
    Map.Entry<Long, String> entry = parIdTipoDonante.entrySet().iterator().next();
    Long donanteId = entry.getKey();
    String tipoDonante = entry.getValue();

    cargarFragmentoEnvios(donanteId, tipoDonante,0, 1, model);

    String paramId = "JURIDICA".equals(tipoDonante) ? "juridicoId" : "humanoId";


    model.addAttribute("viajesUrl", "/api/mapa-viajes?" + paramId + "=" + donanteId + "&page=0&size=1");

    model.addAttribute("donanteId", donanteId);
    model.addAttribute("tipoDonante", tipoDonante);

    return "donantes/mapa-seguimiento";
  }

  @GetMapping("/donantes/mapa-seguimiento/fragmento-envios")
  public String paginarEnvios(
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "1") Integer size,
      @SessionAttribute("userId") Long userId,
      Model model) {
    Map<Long, String> parIdTipoDonante = this.obtenerIdDonante(userId);
    Map.Entry<Long, String> entry = parIdTipoDonante.entrySet().iterator().next();
    Long donanteId = entry.getKey();
    String tipoDonante = entry.getValue();

    model.addAttribute("donanteId", donanteId);
    model.addAttribute("tipoDonante", tipoDonante);

    cargarFragmentoEnvios(donanteId, tipoDonante, page, size, model);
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
      model.addAttribute("viajesMapa",List.of());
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

  private Map<Long, String> obtenerIdDonante(Long userId) {
    try {
      PersonaHumanaResponse personaHumana = this.personaHumanaService.findByUserId(userId);
      if (personaHumana != null) {
        return Map.of(personaHumana.id(), "HUMANA");
      }
    } catch (Exception ignored) {}

    try {
      PersonaJuridicaResponse personaJuridica = this.personaJuridicaService.findByUserId(userId);
      if (personaJuridica != null) {
        return Map.of(personaJuridica.id(), "JURIDICA");
      }
    } catch (Exception ignored) {}

    throw new IllegalStateException("El usuario " + userId + " no tiene un perfil de donante asociado.");
  }
}