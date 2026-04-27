package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion;

import lombok.Getter;

import java.util.List;

@Getter
public class Categoria {
  private String nombre;

  private CriterioDeOrdenamiento criterioDeOrdenamiento;

  private List<String> subCategorias;

  private Long idCategoria;

}
