package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion;

import lombok.Getter;

@Getter
public class SubCategoria {
  private String nombre;
  private Categoria categoria;
  private UnidadDeMedida unidadDeMedida;
  private Long idSubcategoria;
}
