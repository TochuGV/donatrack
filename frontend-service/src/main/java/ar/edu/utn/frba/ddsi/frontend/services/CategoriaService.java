package ar.edu.utn.frba.ddsi.frontend.services;

import ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion.CategoriaResponse;
import java.util.List;

public interface CategoriaService {
  CategoriaResponse findById(Long id);
  List<CategoriaResponse> findAll();
}
