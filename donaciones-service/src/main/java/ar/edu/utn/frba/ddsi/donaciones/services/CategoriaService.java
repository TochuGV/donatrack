package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Categoria;

public interface CategoriaService {
  Categoria getCategoriaPorId(Long idDonacion);
}
