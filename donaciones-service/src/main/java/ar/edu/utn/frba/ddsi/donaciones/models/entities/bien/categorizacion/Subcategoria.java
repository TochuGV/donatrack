package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Subcategoria {
  private String nombre;
  private Categoria categoria;
  private Long idSubcategoria;
}
