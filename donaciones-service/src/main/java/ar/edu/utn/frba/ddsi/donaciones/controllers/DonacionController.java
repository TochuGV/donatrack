package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.*;
import ar.edu.utn.frba.ddsi.donaciones.services.DonacionService;
import ar.edu.utn.frba.ddsi.donaciones.services.LoteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/donaciones")
public class DonacionController {
  private final DonacionService donacionService;
  private final LoteService loteService;

  public DonacionController(DonacionService donacionService, LoteService loteService) {
    this.donacionService = donacionService;
    this.loteService = loteService;
  }

  @GetMapping
  public List<DonacionResponse> getAll() {
    return this.donacionService.getAll();
  }

  @GetMapping(params = "ids")
  public List<DonacionResponse> getAllByIds(@RequestParam List<Long> ids) {
    return this.donacionService.getAllByIds(ids);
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
  public DonacionResponse update(@PathVariable Long id, @Valid @RequestBody CambioEstadoDonacionRequest request) {
    return this.donacionService.cambiarEstadoDonacionPorId(id, request);
  }

  @PatchMapping
  public List<DonacionResponse> updateAll(@Valid @RequestBody CambioEstadoDonacionesRequest request) {
    return this.donacionService.cambiarEstadoDonacionesPorId(request);
  }

  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    this.donacionService.delete(id);
  }
}
