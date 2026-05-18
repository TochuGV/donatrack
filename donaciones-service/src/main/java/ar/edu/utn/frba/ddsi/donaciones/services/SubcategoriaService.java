package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;

public interface SubcategoriaService {
  Subcategoria getSubcategoriaPorId(Long idSubcategoria);
}
