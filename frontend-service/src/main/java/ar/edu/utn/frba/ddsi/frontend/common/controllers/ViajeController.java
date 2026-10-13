package ar.edu.utn.frba.ddsi.frontend.common.controllers;

import ar.edu.utn.frba.ddsi.common.dto.error.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.donacion.DonacionDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.ruta.ParadaDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.dto.viaje.ViajeResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.logistica.services.ViajeService;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@Controller("commonViajeController")
@ResponseBody
@RequestMapping("/api/mapa-viajes")
@RequiredArgsConstructor
public class ViajeController {

  private final ViajeService viajeService;

  @GetMapping
  public PageResponse<ViajeResponse> getViajesActivos(
      @RequestParam(required = false) Long entidadId,
      @RequestParam(required = false) Long humanoId,
      @RequestParam(required = false) Long juridicaId,
      @RequestParam(defaultValue = "0") Integer page,
      @RequestParam(defaultValue = "1") Integer size
  ) {

    // Llamamos directamente al servicio, que ya contiene la lógica de paginado
    // y de filtrado (si se envían IDs).
    // Mandamos "activo = true" para traer siempre los viajes en curso.
    return viajeService.findAll(true, entidadId, humanoId, juridicaId, page, size);
  }

  private boolean tieneEntregaActiva(
      ViajeResponse viaje, Long entidadId, Long humanoId, Long juridicaId) {
    if (viaje.ruta() == null || viaje.ruta().paradas() == null) return false;
    return viaje.ruta().paradas().stream()
        .map(ParadaDTO::entregaAsociada)
        .filter(Objects::nonNull)
        .filter(this::estaEnTraslado)
        .filter(entrega -> entrega.donaciones() != null)
        .flatMap(entrega -> entrega.donaciones().stream())
        .anyMatch(donacion -> coincideDestinatario(donacion, entidadId, humanoId, juridicaId));
  }

  private boolean estaEnTraslado(EntregaResponse entrega) {
    if (entrega.historialRegistroEstadoEntrega() == null
        || entrega.historialRegistroEstadoEntrega().isEmpty()) return false;
    return "EN_TRASLADO".equals(entrega.historialRegistroEstadoEntrega()
        .getLast().estadoEntrega());
  }

  private boolean coincideDestinatario(
      DonacionDTO donacion, Long entidadId, Long humanoId, Long juridicaId) {
    if (entidadId != null) {
      return donacion.contactoEntidad() != null
          && entidadId.equals(donacion.contactoEntidad().id());
    }
    return donacion.contactoDonante() != null
        && (humanoId != null && humanoId.equals(donacion.contactoDonante().id())
            || juridicaId != null && juridicaId.equals(donacion.contactoDonante().id()));
  }
}

