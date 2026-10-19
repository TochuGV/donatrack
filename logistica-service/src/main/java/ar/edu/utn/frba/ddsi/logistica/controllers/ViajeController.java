package ar.edu.utn.frba.ddsi.logistica.controllers;


import ar.edu.utn.frba.ddsi.common.dto.pageable.PageResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.donacion.DonacionDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.viaje.ViajeResponse;
import ar.edu.utn.frba.ddsi.logistica.services.EntregaService;
import ar.edu.utn.frba.ddsi.logistica.services.ViajeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/viajes")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN') or hasAuthority('VER_VIAJES')")
public class ViajeController {
  private final ViajeService service;
  private final EntregaService entregaService;
  @GetMapping
  public PageResponse<ViajeResponse> getAll(
      @RequestParam(name = "activo", required = false) Boolean activo,
      @RequestParam(name = "entidadId", required = false) Long entidadId,
      @RequestParam(name = "humanoId", required = false) Long humanoId,
      @RequestParam(name = "juridicaId", required = false) Long juridicaId,
      @PageableDefault(size = 9) Pageable pageable
  ) {
    return PageResponse.from(this.service.getAll(activo, entidadId, humanoId, juridicaId, pageable));
  }

  @GetMapping(params = "idsEntregas")
  public List<ViajeResponse> getAllViajesAsociadosAEntregas(
      @RequestParam(name = "idsEntregas", required = false) List<String> idsEntregas
  ) {
    return this.service.getAllByEntregasIds(idsEntregas);
  }

  @GetMapping(params = "idsDonaciones")
  public List<ViajeResponse> getAllViajesAsociadosADonaciones(
      @RequestParam(name = "idsDonaciones", required = false) List<Long> idsDonaciones
  ) {
    return this.service.getAllByDonacionesIds(idsDonaciones);
  }

  @GetMapping("/entregas")
  public PageResponse<EntregaResponse> getAllEntregasEnTraslado(
      @RequestParam(name = "entidadId", required = false) Long entidadId,
      @PageableDefault(size = 9) Pageable pageable
  ) {
    return PageResponse.from(this.entregaService.obtenerEntregasEnTraslado(entidadId, pageable));
  }

  @GetMapping("/entregas/donaciones")
  public PageResponse<DonacionDTO> getAllDonacionesEnTraslado(
      @RequestParam(name = "humanoId", required = false) Long humanoId,
      @RequestParam(name = "juridicaId", required = false) Long juridicaId,
      @PageableDefault(size = 9) Pageable pageable
  ) {
    return PageResponse.from(this.entregaService.obtenerDonacionesEnTraslado(humanoId, juridicaId, pageable));
  }

  @GetMapping("/{id}")
  public ViajeResponse getById(@PathVariable String id) {
    return this.service.getById(id);
  }
}
