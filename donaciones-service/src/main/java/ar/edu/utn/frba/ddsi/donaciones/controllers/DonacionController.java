package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.common.dto.pageable.PageResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.*;
import ar.edu.utn.frba.ddsi.donaciones.dto.landing.MetricasLandingResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.TipoDonante;
import ar.edu.utn.frba.ddsi.donaciones.services.DonacionService;
import ar.edu.utn.frba.ddsi.donaciones.services.LoteService;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/donaciones")
public class DonacionController {
  private final DonacionService donacionService;
  private final LoteService loteService;

  @GetMapping
  @PreAuthorize("hasRole('ADMIN') or (hasAnyAuthority('VER_DONACION') and " +
    "(@authorizationUtil.esPersonaHumanaDelUsuario(#filtros?.idDonanteHumano) or " +
    "@authorizationUtil.esPersonaJuridicaDelUsuario(#filtros?.idDonanteJuridico) or " +
    "@authorizationUtil.esEntidadBeneficiariaDelUsuario(#filtros?.idEntidad)))")
  public PageResponse<DonacionResponse> getAll(
      FiltrosDonacion filtros, //puede tener o no tener filtros
      @PageableDefault(size = 9) Pageable pageable) {
    return PageResponse.from(this.donacionService.getAllFiltered(filtros, pageable));
  }

  /*
  @GetMapping
  @PreAuthorize("hasAnyAuthority('VER_DONACION') and " +
    "(@authorizationUtil.esPersonaHumanaDelUsuario(#filtros?.idDonanteHumano) or " +
    "@authorizationUtil.esPersonaJuridicaDelUsuario(#filtros?.idDonanteJuridico))")
  public List<DonacionResponse> getAllList(
    FiltrosDonacion filtros) {
    return this.donacionService.getAllFilteredList(filtros);
  }
  */

  @GetMapping(params = "ids")
  @PreAuthorize("hasAnyAuthority('SERV_VER_DONACION')")
  public List<DonacionResponse> getAllById(@RequestParam List<Long> ids) {
    return this.donacionService.getAllById(ids);
  }

  @GetMapping("/metricas")
  @PreAuthorize("hasAnyAuthority('VER_DONACION')")
  public MetricasDonacionesResponse getMetricas(
      @RequestParam(required = false) java.time.LocalDate desde,
      @RequestParam(required = false) java.time.LocalDate hasta) {
    return this.donacionService.obtenerMetricas(desde, hasta);
  }

  @GetMapping("/metricas/donante")
  @PreAuthorize("hasRole('ADMIN') or (hasAuthority('VER_DONACION') and @authorizationUtil.esDonanteDelUsuario(#donanteId, #tipoDonante))")
  public MetricasDonanteDonacionesResponse getMetricasDonante(
      @RequestParam Long donanteId,
      @RequestParam TipoDonante tipoDonante) {
    return this.donacionService.obtenerMetricasDonante(donanteId, tipoDonante);
  }

  @GetMapping("/metricas/landing")
  public MetricasLandingResponse getMetricasLanding() {
    return this.donacionService.obtenerMetricasLanding();
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAnyAuthority('VER_DONACION')")
  public DonacionResponse getById(@PathVariable Long id) {
    return this.donacionService.getById(id);
  }

  @PostMapping
  @PreAuthorize("hasRole('ADMIN') and hasAuthority('CREAR_DONACION')")
  @ResponseStatus(HttpStatus.CREATED)
  public LoteDeDonacionResponse create(@Valid @RequestBody LoteDeDonacionRequest request) {
    return this.loteService.registrarCarga(request);
  }

  @PatchMapping("/{id}")
  @PreAuthorize("@authorizationUtil.puedeActualizarDonacion(#id, #request)")
  public DonacionResponse update(@PathVariable Long id, @Valid @RequestBody DonacionUpdateRequest request) {
    return this.donacionService.updateById(id, request);
  }

  @PatchMapping
  @PreAuthorize("hasAnyAuthority('SERV_EDITAR_DONACIONES')")
  public List<DonacionResponse> updateAllEstado(@Valid @RequestBody CambioEstadoDonacionesRequest request) {
    return this.donacionService.cambiarEstadoDonacionesPorId(request);
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN') and hasAnyAuthority('EDITAR_DONACION')")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    this.donacionService.delete(id);
  }
}
