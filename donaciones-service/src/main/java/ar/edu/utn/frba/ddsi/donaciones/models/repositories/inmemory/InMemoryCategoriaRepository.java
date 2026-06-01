package ar.edu.utn.frba.ddsi.donaciones.models.repositories.inmemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.TipoDeProducto;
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
  /*public InMemoryCategoriaRepository() {
    Categoria categoria1 = new Categoria("categoria Generica", TipoDeProducto.GENERICO);
    categoria1.setId(generadorId.siguiente());
    categorias.add(categoria1);
  }*/
  @Override
  public Optional<Categoria> findById(Long idCategoriaBuscada){
    return categorias.stream().filter(categoria -> categoria.getId().equals(idCategoriaBuscada)).findFirst();
  }

  @Override
  public Categoria save(Categoria categoria) {
    if (categoria.getId() == null)
      categoria.setId(generadorId.siguiente());
    categorias.add(categoria);
    return categoria;
  }

  @Override
  public Integer contarCategorias() {
    return categorias.size();
  }
}

