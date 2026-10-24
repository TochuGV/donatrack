package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.SubcategoriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/subcategorias")
public class SubcategoriaController {
  private final SubcategoriaService subcategoriaService;

  @GetMapping
  public List<SubcategoriaResponse> getAll(@RequestParam(value = "categoriaId", required = false) Long categoriaId) {
    if (categoriaId != null) {
      return this.subcategoriaService.getAllByCategoriaId(categoriaId);
    }
    return this.subcategoriaService.getAll();
  }

  @GetMapping("/{id}")
  public SubcategoriaResponse getById(@PathVariable Long id) {
    return this.subcategoriaService.getSubcategoriaPorId(id);
  }
}
