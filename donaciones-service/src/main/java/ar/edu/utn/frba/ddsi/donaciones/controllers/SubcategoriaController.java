package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.CategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.CategoriaService;
import ar.edu.utn.frba.ddsi.donaciones.services.SubcategoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/subcategorias")
public class SubcategoriaController {
  private final SubcategoriaService subcategoriaService;

  @GetMapping("/{id}")
  public SubcategoriaResponse getById(@PathVariable Long id) {
    return this.subcategoriaService.getSubcategoriaPorId(id);
  }

  @GetMapping(params = "categoriaId")
  public List<SubcategoriaResponse> getAllById(@RequestParam Long categoriaId) {
    return this.subcategoriaService.getAllByCategoriaId(categoriaId);
  }

}
