package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.CategoriaResponse;
import java.util.List;

public interface CategoriaService {
  List<CategoriaResponse> getAll();
  CategoriaResponse getById(Long id);
}
