package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

import lombok.Getter;

public class Categoria {
  private NombreCategoria nombreCategoria;
  @Getter
  private boolean requiereVerEstado;
}
