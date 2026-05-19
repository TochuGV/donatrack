package ar.edu.utn.frba.ddsi.donaciones.models.repositories.inmemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.CategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.SubcategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class InMemoryCategoriaRepository implements CategoriaRepository {
  private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();
  private final List<Categoria> categorias = new ArrayList<>();

  @Override
  public Optional<Categoria> findById(Long idCategoriaBuscada){
    return categorias.stream().filter(categoria -> categoria.getIdCategoria().equals(idCategoriaBuscada)).findFirst();
  }
}
