package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.SubcategoriaResponse;
import java.util.List;

public interface SubcategoriaService {
  SubcategoriaResponse getSubcategoriaPorId(Long idSubcategoria);
  List<SubcategoriaResponse> getAllByCategoriaId(Long categoriaId);
  List<SubcategoriaResponse> getAll();
}
