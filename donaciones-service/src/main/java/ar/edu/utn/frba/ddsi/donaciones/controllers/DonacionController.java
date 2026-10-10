package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.*;
import ar.edu.utn.frba.ddsi.donaciones.services.DonacionService;
import ar.edu.utn.frba.ddsi.donaciones.services.LoteService;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/donaciones")
public class DonacionController {
  private final DonacionService donacionService;
  private final LoteService loteService;

  @GetMapping
  public List<DonacionResponse> getAll(FiltrosDonacion filtros) { //puede tener o no tener filtros
    return this.donacionService.getAllFiltered(filtros);
  }
  @GetMapping(params = "ids")
  public List<DonacionResponse> getAllById(@RequestParam List<Long> ids) {
    return this.donacionService.getAllById(ids);
  }

  @GetMapping("/metricas")
  public MetricasDonacionesResponse getMetricas(
      @RequestParam(required = false) java.time.LocalDate desde,
      @RequestParam(required = false) java.time.LocalDate hasta) {
    return this.donacionService.obtenerMetricas(desde, hasta);
  }

  @GetMapping("/{id}")
  public DonacionResponse getById(@PathVariable Long id) {
    return this.donacionService.getById(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public LoteDeDonacionResponse create(@Valid @RequestBody LoteDeDonacionRequest request) {
    return this.loteService.registrarCarga(request);
  }

  @PatchMapping("/{id}")
  public DonacionResponse update(@PathVariable Long id, @Valid @RequestBody DonacionUpdateRequest request) {
    return this.donacionService.updateById(id, request);
  }

  @PatchMapping
  public List<DonacionResponse> updateAllEstado(@Valid @RequestBody CambioEstadoDonacionesRequest request) {
    return this.donacionService.cambiarEstadoDonacionesPorId(request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    this.donacionService.delete(id);
  }
}
