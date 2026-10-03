package ar.edu.utn.frba.ddsi.frontend.services;

import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion.SubcategoriaResponse;
import java.util.List;

public interface SubcategoriaService {
  SubcategoriaResponse findById(Long id);
  List<SubcategoriaResponse> findAllByCategoriaId(Long categoriaId);
}
