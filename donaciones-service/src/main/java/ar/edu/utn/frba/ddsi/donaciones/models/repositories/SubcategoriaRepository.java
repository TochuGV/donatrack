package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Categoria;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import java.util.Optional;

public interface SubcategoriaRepository {
  Optional<Subcategoria> findById(Long idSubcategoriaBuscada);
  Subcategoria save(Subcategoria subcategoria);
}
