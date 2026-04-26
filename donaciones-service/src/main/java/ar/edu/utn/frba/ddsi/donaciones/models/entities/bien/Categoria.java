package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

import lombok.Getter;

import java.util.List;

@Getter
public class Categoria {
  private String nombre;

  private CriterioDeOrdenamiento criterioDeOrdenamiento;

  private List<SubCategoria> subCategorias;

  private Long idCategoria;

}
