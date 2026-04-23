package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

import lombok.Getter;

@Getter
public class SubCategoria {

  private String nombre;

  private Categoria categoria;

  private boolean esPerecedero;

  private UnidadDeMedida unidadDeMedida;
}
