package ar.edu.utn.frba.ddsi.donaciones.models.repositories.inmemory;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.TipoDeProducto;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.SubcategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class InMemorySubcategoriaRepository implements SubcategoriaRepository {
  private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();
  private final List<Subcategoria> subcategorias = new ArrayList<>();


  /*public InMemoryCategoriaRepository() {
    Categoria categoria1 = new Subcategoria("categoria Generica", new Categoria());
    categoria1.setId(generadorId.siguiente());
    subcategorias.add(categoria1);
  }*/

  @Override
  public Optional<Subcategoria> findById(Long idSubcategoriaBuscada){
    return subcategorias.stream().filter(subcategoria -> subcategoria.getId().equals(idSubcategoriaBuscada)).findFirst();
  }

  @Override
  public Subcategoria save(Subcategoria subcategoria) {
    if (subcategoria.getId() == null)
      subcategoria.setId(generadorId.siguiente());
    subcategorias.add(subcategoria);
    return subcategoria;
  }
}
