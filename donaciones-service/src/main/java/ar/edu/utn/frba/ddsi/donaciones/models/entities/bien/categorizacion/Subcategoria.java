package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion;

import lombok.Getter;

@Getter
public class Subcategoria {
  private String nombre;
  private Categoria categoria;
  private Long idSubcategoria;
}
