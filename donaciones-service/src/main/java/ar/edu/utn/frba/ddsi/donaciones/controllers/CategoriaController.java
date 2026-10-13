package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.CategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.services.CategoriaService;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/categorias")
public class CategoriaController {
  private final CategoriaService categoriaService;

  @GetMapping
  public List<CategoriaResponse> getAll() {
    return this.categoriaService.getAll();
  }

  @GetMapping("/{id}")
  public CategoriaResponse getById(@PathVariable Long id) {
    return this.categoriaService.getCategoriaPorId(id);
  }
}
