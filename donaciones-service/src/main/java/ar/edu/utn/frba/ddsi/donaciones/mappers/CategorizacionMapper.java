package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.CandidatosAsignacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.CategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.SubcategoriaResponse;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import org.springframework.stereotype.Component;

@Component
public class CategorizacionMapper {
  public CategoriaResponse toCategoriaResponse(Categoria categoria) {
    return new CategoriaResponse(
      categoria.getId(),
      categoria.getNombre(),
      categoria.getTipoDeProducto()
    );
  }

  public SubcategoriaResponse toSubcategoriaResponse(Subcategoria subcategoria) {
    return new SubcategoriaResponse(
      subcategoria.getId(),
      subcategoria.getNombre(),
      this.toCategoriaResponse(subcategoria.getCategoria()),
      subcategoria.getUnidadDePeso()
    );
  }

}
