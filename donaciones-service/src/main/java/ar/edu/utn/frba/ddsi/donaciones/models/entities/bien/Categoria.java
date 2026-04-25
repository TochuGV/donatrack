package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

import lombok.Getter;

import java.util.List;

@Getter
public class Categoria {
  private String nombre;

  private Enum CriterioDeOrdenamiento;

  private List<SubCategoria> subCategorias;

}
