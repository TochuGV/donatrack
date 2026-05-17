package ar.edu.utn.frba.ddsi.donaciones.models.repositories;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Categoria;

import java.util.Optional;

public interface SubcategoriaRepository {
  public Optional<Categoria> findById(Long idSubcategoriaBuscada);
}
