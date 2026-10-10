package ar.edu.utn.frba.ddsi.logistica.controllers;


import ar.edu.utn.frba.ddsi.common.dto.error.PageResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.viaje.ViajeResponse;
import ar.edu.utn.frba.ddsi.logistica.services.ViajeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/viajes")
@RequiredArgsConstructor
public class ViajeController {
  private final ViajeService service;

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

  @GetMapping("/{id}")
  public ViajeResponse getById(@PathVariable String id) {
    return this.service.getById(id);
  }
}
